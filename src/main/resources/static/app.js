const $ = id => document.getElementById(id);
const money = value => '₹' + Number(value || 0).toFixed(2);
const esc = value => String(value ?? '').replace(/[&<>"']/g, char => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
}[char]));

let products = [];
let categories = [];
let users = [];
let orders = [];
let cart = [];
let currentUser = null;
let csrfToken = '';

async function api(path, options = {}) {
    const method = (options.method || 'GET').toUpperCase();
    const headers = new Headers(options.headers || {});
    headers.set('Content-Type', 'application/json');
    if (!['GET', 'HEAD', 'OPTIONS'].includes(method) && csrfToken) {
        headers.set('X-XSRF-TOKEN', csrfToken);
    }

    const response = await fetch('/api' + path, {
        ...options,
        credentials: 'same-origin',
        headers
    });
    const raw = await response.text();
    let data;
    try {
        data = raw ? JSON.parse(raw) : null;
    } catch {
        data = null;
    }
    if (!response.ok) {
        const error = new Error(data?.error || data?.detail || data?.message || raw || 'Request failed');
        error.status = response.status;
        throw error;
    }
    return data;
}

async function loadCsrfToken() {
    const response = await fetch('/api/auth/csrf', { credentials: 'same-origin' });
    if (!response.ok) {
        throw new Error('Unable to prepare a secure sign-in request.');
    }
    const data = await response.json();
    csrfToken = data.token;
}

function notify(text, error = false) {
    const notice = $('notice');
    notice.textContent = text;
    notice.className = 'notice ' + (error ? 'err' : 'ok');
    setTimeout(() => {
        notice.textContent = '';
        notice.className = 'notice';
    }, 5000);
}

function authNotify(text, error = false) {
    const notice = $('authNotice');
    if (!text) {
        notice.className = 'notice hidden';
        notice.textContent = '';
        return;
    }
    notice.textContent = text;
    notice.className = 'notice ' + (error ? 'err' : 'ok');
}

function page(id) {
    document.querySelectorAll('.page').forEach(section => {
        section.classList.toggle('hidden', section.id !== id);
    });
    document.querySelectorAll('nav button').forEach(button => {
        button.classList.toggle('active', button.dataset.page === id);
    });
    $('pageTitle').textContent = id[0].toUpperCase() + id.slice(1);
    if (id === 'cart') loadCart();
    if (id === 'orders') loadOrders();
}

document.querySelectorAll('nav button').forEach(button => {
    button.onclick = () => page(button.dataset.page);
});

function applyRole() {
    const role = currentUser.role;
    const isAdmin = role === 'ADMIN' || role === 'SUPER_ADMIN';
    const isSuperAdmin = role === 'SUPER_ADMIN';
    const isUser = role === 'USER';

    document.querySelectorAll('.admin-only').forEach(element => {
        element.classList.toggle('hidden', !isAdmin);
    });
    document.querySelectorAll('.super-only').forEach(element => {
        element.classList.toggle('hidden', !isSuperAdmin);
    });
    document.querySelectorAll('.user-only').forEach(element => {
        element.classList.toggle('hidden', !isUser);
    });
    document.querySelector('[data-page="orders"]').classList.toggle('hidden', role === 'ADMIN');
}

async function showApp() {
    document.body.classList.add('authenticated');
    $('currentAccount').textContent = `${currentUser.name} · ${currentUser.role}`;
    $('cartUserId').value = currentUser.id;
    $('addressUserId').value = currentUser.id;
    applyRole();
    await refresh();
    page('dashboard');
}

function showAuth() {
    document.body.classList.remove('authenticated');
}

$('showSignup').onclick = () => {
    $('loginForm').classList.add('hidden');
    $('signupForm').classList.remove('hidden');
    authNotify('');
};
$('showLogin').onclick = () => {
    $('signupForm').classList.add('hidden');
    $('loginForm').classList.remove('hidden');
    authNotify('');
};

$('signupForm').onsubmit = async event => {
    event.preventDefault();
    const email = $('signupEmail').value;
    try {
        await api('/auth/register', {
            method: 'POST',
            body: JSON.stringify({
                name: $('signupName').value,
                email,
                password: $('signupPassword').value
            })
        });
        $('signupForm').reset();
        $('loginEmail').value = email;
        $('signupForm').classList.add('hidden');
        $('loginForm').classList.remove('hidden');
        authNotify('Account created. Sign in with your new credentials.');
    } catch (error) {
        authNotify(error.message, true);
    }
};

$('loginForm').onsubmit = async event => {
    event.preventDefault();
    try {
        await api('/auth/login', {
            method: 'POST',
            body: JSON.stringify({
                email: $('loginEmail').value,
                password: $('loginPassword').value
            })
        });
        await loadCsrfToken();
        currentUser = await api('/auth/me');
        authNotify('');
        await showApp();
    } catch (error) {
        authNotify(error.message, true);
    }
};

$('logoutButton').onclick = async () => {
    try {
        await api('/auth/logout', { method: 'POST' });
        currentUser = null;
        showAuth();
        $('loginForm').reset();
        await loadCsrfToken();
    } catch (error) {
        notify(error.message, true);
    }
};

async function start() {
    try {
        await loadCsrfToken();
        currentUser = await api('/auth/me');
        await showApp();
    } catch (error) {
        showAuth();
        if (error.status !== 401) authNotify(error.message, true);
    }
}

async function refresh() {
    try {
        [products, categories] = await Promise.all([
            api('/products'),
            api('/categories')
        ]);
        users = [];
        orders = [];
        if (currentUser.role === 'SUPER_ADMIN') {
            [users, orders] = await Promise.all([api('/users'), api('/orders')]);
        } else if (currentUser.role === 'USER') {
            orders = await api(`/orders/user/${currentUser.id}`);
        }
        $('productCount').textContent = products.length;
        $('categoryCount').textContent = categories.length;
        $('userCount').textContent = currentUser.role === 'SUPER_ADMIN' ? users.length : '—';
        $('orderCount').textContent = orders.length;
        render();
    } catch (error) {
        notify(error.message, true);
    }
}

function render() {
    const categoryOptions = categories.map(category =>
        `<option value="${category.id}">${esc(category.name)}</option>`
    ).join('');
    $('productCategory').innerHTML = '<option value="">Select category</option>' + categoryOptions;
    $('categoryFilter').innerHTML = '<option value="">All categories</option>' + categoryOptions;
    $('productRows').innerHTML = products.map(product => `<tr data-cat="${product.category?.id || ''}">
        <td><b>${esc(product.name)}</b><br><small>${esc(product.description || '')}</small></td>
        <td>${esc(product.category?.name || '—')}</td><td>${money(product.price)}</td><td>${product.inventory}</td>
        <td>${product.enabled ? 'Enabled' : 'Disabled'}</td><td>${
            ['ADMIN', 'SUPER_ADMIN'].includes(currentUser.role)
                ? `<button class="secondary" onclick="editProduct(${product.id})">Edit</button>` : ''
        } ${
            currentUser.role === 'USER'
                ? `<button onclick="addToCart(${product.id})">Add to cart</button>` : ''
        }</td></tr>`).join('') || '<tr><td colspan="6">No products found.</td></tr>';
    $('categoryRows').innerHTML = categories.map(category => `<article class="categorycard">
        <b>${esc(category.name)}</b><p>${esc(category.description || '')}</p>
        <small>Category ID: ${category.id}</small></article>`).join('') || '<p>No categories created.</p>';
    $('shopRows').innerHTML = products.filter(product => product.enabled).map(product =>
        `<div class="item"><span><b>${esc(product.name)}</b><br>${money(product.price)} · stock ${product.inventory}</span>
        <button onclick="addToCart(${product.id})">Add</button></div>`
    ).join('') || 'No enabled products';
    $('userRows').innerHTML = users.map(user => `<tr><td>${esc(user.name)}</td><td>${esc(user.email)}</td>
        <td>${esc(user.role)}</td><td>${user.id}</td></tr>`).join('') ||
        '<tr><td colspan="4">No users found.</td></tr>';
    renderOrders();
}

$('showProduct').onclick = () => {
    $('productForm').classList.remove('hidden');
    $('productForm').reset();
    $('productId').value = '';
};
$('cancelProduct').onclick = () => $('productForm').classList.add('hidden');

window.editProduct = id => {
    const product = products.find(item => item.id === id);
    if (!product) return;
    $('productForm').classList.remove('hidden');
    $('productId').value = product.id;
    $('productName').value = product.name;
    $('productPrice').value = product.price;
    $('productStock').value = product.inventory;
    $('productDescription').value = product.description || '';
    $('productEnabled').checked = product.enabled;
    $('productCategory').value = product.category?.id || '';
};

$('productForm').onsubmit = async event => {
    event.preventDefault();
    const id = $('productId').value;
    const body = {
        name: $('productName').value,
        price: Number($('productPrice').value),
        inventory: Number($('productStock').value),
        description: $('productDescription').value,
        enabled: $('productEnabled').checked,
        category: $('productCategory').value ? { id: Number($('productCategory').value) } : null
    };
    try {
        await api('/products' + (id ? '/' + id : ''), {
            method: id ? 'PUT' : 'POST',
            body: JSON.stringify(body)
        });
        $('productForm').classList.add('hidden');
        await refresh();
        notify('Product saved successfully');
    } catch (error) {
        notify(error.message, true);
    }
};

$('categoryForm').onsubmit = async event => {
    event.preventDefault();
    try {
        await api('/categories', {
            method: 'POST',
            body: JSON.stringify({
                name: $('categoryName').value,
                description: $('categoryDescription').value
            })
        });
        event.target.reset();
        await refresh();
        notify('Category added');
    } catch (error) {
        notify(error.message, true);
    }
};

$('userForm').onsubmit = async event => {
    event.preventDefault();
    try {
        await api('/users', {
            method: 'POST',
            body: JSON.stringify({
                name: $('userName').value,
                email: $('userEmail').value,
                password: $('userPassword').value,
                role: $('userRole').value
            })
        });
        event.target.reset();
        await refresh();
        notify('Account created');
    } catch (error) {
        notify(error.message, true);
    }
};

$('addressForm').onsubmit = async event => {
    event.preventDefault();
    try {
        const address = await api(`/users/${currentUser.id}/addresses`, {
            method: 'POST',
            body: JSON.stringify({
                line1: $('addressLine').value,
                city: $('addressCity').value,
                state: $('addressState').value,
                postalCode: $('addressPostal').value
            })
        });
        $('addressId').value = address.id;
        event.target.reset();
        $('addressUserId').value = currentUser.id;
        notify('Address saved. Address ID: ' + address.id);
    } catch (error) {
        notify(error.message, true);
    }
};

window.addToCart = async id => {
    try {
        await api('/cart/items', {
            method: 'POST',
            body: JSON.stringify({ userId: currentUser.id, productId: id, quantity: 1 })
        });
        await loadCart();
        notify('Item added to cart');
    } catch (error) {
        notify(error.message, true);
    }
};

async function loadCart() {
    if (currentUser.role !== 'USER') return;
    try {
        cart = await api('/cart/' + currentUser.id);
        renderCart();
    } catch (error) {
        notify(error.message, true);
    }
}

function renderCart() {
    $('cartRows').innerHTML = cart.map(item => `<div class="item">
        <span>${esc(item.product.name)} × ${item.quantity}<br>${money(item.product.price * item.quantity)}</span>
        <span><button class="secondary" onclick="changeQty(${item.id},${item.quantity - 1})">−</button>
        <button class="secondary" onclick="changeQty(${item.id},${item.quantity + 1})">＋</button>
        <button class="secondary" onclick="removeCartItem(${item.id})">Remove</button></span></div>`
    ).join('') || 'Cart is empty';
    $('cartTotal').textContent = 'Total: ' + money(cart.reduce(
        (sum, item) => sum + item.product.price * item.quantity, 0
    ));
}

window.changeQty = async (id, quantity) => {
    if (quantity < 1) return window.removeCartItem(id);
    try {
        await api(`/cart/items/${id}?quantity=${quantity}`, { method: 'PUT' });
        await loadCart();
    } catch (error) {
        notify(error.message, true);
    }
};

window.removeCartItem = async id => {
    try {
        await api('/cart/items/' + id, { method: 'DELETE' });
        await loadCart();
    } catch (error) {
        notify(error.message, true);
    }
};

$('checkout').onclick = async () => {
    try {
        const order = await api('/checkout', {
            method: 'POST',
            body: JSON.stringify({
                userId: currentUser.id,
                addressId: Number($('addressId').value)
            })
        });
        await loadCart();
        await refresh();
        notify('Order #' + order.id + ' placed successfully. Inventory updated.');
    } catch (error) {
        notify(error.message, true);
    }
};

async function loadOrders() {
    try {
        if (currentUser.role === 'SUPER_ADMIN') {
            orders = await api('/orders');
        } else if (currentUser.role === 'USER') {
            orders = await api(`/orders/user/${currentUser.id}`);
        } else {
            orders = [];
        }
        $('orderCount').textContent = orders.length;
        renderOrders();
    } catch (error) {
        notify(error.message, true);
    }
}

function renderOrders() {
    $('orderRows').innerHTML = orders.map(order => `<tr>
        <td>#${order.id}</td><td>${esc(order.user?.name || order.user?.id)}</td>
        <td>${money(order.total)}</td><td>${esc(order.status)}</td>
        <td>${order.createdAt ? new Date(order.createdAt).toLocaleString() : '—'}</td></tr>`
    ).join('') || '<tr><td colspan="5">No orders yet.</td></tr>';
}

$('refreshOrders').onclick = loadOrders;
$('productSearch').oninput = filterProducts;
$('categoryFilter').onchange = filterProducts;

function filterProducts() {
    const query = $('productSearch').value.toLowerCase();
    const category = $('categoryFilter').value;
    document.querySelectorAll('#productRows tr').forEach(row => {
        row.hidden = !row.textContent.toLowerCase().includes(query) ||
            (category && row.dataset.cat !== category);
    });
}

start();
