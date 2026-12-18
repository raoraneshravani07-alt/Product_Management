# Product Management & Order Processing System

A college-assignment implementation using Spring Boot 3, Spring Data JPA, Hibernate, MySQL and a browser-based frontend.

## Features mapped to the assignment
- Roles: `USER`, `ADMIN`, `SUPER_ADMIN`, with session-based login and server-enforced authorization.
- Public sign-up creates `USER` accounts only. The first `SUPER_ADMIN` is bootstrapped from environment variables; signed-in super admins can create accounts with any role.
- Passwords are stored as BCrypt hashes. The browser uses an HTTP-only session cookie and CSRF protection for state-changing requests.
- USER flow: view enabled products and categories, add/update/remove cart items, add address, checkout.
- ADMIN flow: add/update products, set price and inventory, enable/disable products, assign categories.
- SUPER ADMIN flow: ADMIN capabilities plus create users/assign roles, create categories and view all orders.
- Checkout validates the complete cart before changing stock; insufficient stock or disabled products reject checkout. A successful checkout reduces inventory, creates order/order items and clears the cart.
- Layered structure: controller, service, repository, model, DTO and exception packages; validation annotations and global exception handling.

> This assignment application now has basic session authentication and role checks. Review and harden it further before deploying to the public internet.

## Requirements
- JDK 17 or later
- Maven 3.8+ (or use the included Maven Wrapper if added)
- MySQL 8+

## Database setup
1. Start MySQL and create the database:
   ```sql
   CREATE DATABASE product_order_db;
   ```
2. Open `src/main/resources/application.properties` and set your own MySQL username and password. Never commit real credentials to GitHub.
3. Hibernate creates/updates the tables on startup (`spring.jpa.hibernate.ddl-auto=update`).

## Run in VS Code
1. Install **Extension Pack for Java** and **Spring Boot Extension Pack**.
2. Open this extracted project folder in VS Code.
3. In the VS Code terminal, run `mvn -version` to confirm Maven is installed and on PATH.
4. Configure the initial super-admin credentials in the same terminal before the first launch:
   ```powershell
   $env:BOOTSTRAP_SUPER_ADMIN_EMAIL = "admin@example.com"
   $env:BOOTSTRAP_SUPER_ADMIN_PASSWORD = "choose-a-strong-password"
   ```
   Use your own values; the password must be 8–72 UTF-8 bytes. On startup, the app creates this account if it does not exist. Keep these values private.
5. Run `mvn spring-boot:run`.
6. Open `http://localhost:8080` in your browser. Sign in as the bootstrapped super admin, or use **Create an account** to register as a user.

## API list
| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/auth/csrf` | Get a CSRF token for browser requests |
| POST | `/api/auth/register` | Public registration as `USER` |
| POST | `/api/auth/login` | Sign in with email and password |
| GET | `/api/auth/me` | Get the signed-in account |
| POST | `/api/auth/logout` | Sign out |
| GET | `/api/products` | List enabled products |
| POST | `/api/products` | Add product (`ADMIN` or `SUPER_ADMIN`) |
| PUT | `/api/products/{id}` | Update product (`ADMIN` or `SUPER_ADMIN`) |
| GET | `/api/categories` | List categories |
| POST | `/api/categories` | Add category (SUPER ADMIN) |
| GET | `/api/users` | List users (`SUPER_ADMIN`) |
| POST | `/api/users` | Create account with selected role (`SUPER_ADMIN`) |
| PUT | `/api/users/{id}/role?role=ADMIN` | Assign role |
| POST | `/api/users/{userId}/addresses` | Add address |
| GET | `/api/cart/{userId}` | Get user's cart |
| POST | `/api/cart/items` | Add item to cart |
| PUT | `/api/cart/items/{itemId}?quantity=2` | Update cart quantity |
| DELETE | `/api/cart/items/{itemId}` | Remove cart item |
| POST | `/api/checkout` | Validate cart and place order |
| GET | `/api/orders/user/{userId}` | View user's orders |
| GET | `/api/orders` | View all orders (SUPER ADMIN) |

Browser requests manage the session and CSRF token automatically. Direct API clients must retain the `JSESSIONID` and `XSRF-TOKEN` cookies; send the CSRF token in the `X-XSRF-TOKEN` header on every `POST`, `PUT`, and `DELETE`.

## Sample requests
Public user registration:
```http
POST /api/auth/register
Content-Type: application/json

{"name":"Demo User","email":"demo@example.com","password":"choose-a-strong-password"}
```

Sign in to receive the session cookie:
```http
POST /api/auth/login
Content-Type: application/json

{"email":"demo@example.com","password":"choose-a-strong-password"}
```

Create a category:
```http
POST /api/categories
Content-Type: application/json
Cookie: JSESSIONID=<super-admin-session>
X-XSRF-TOKEN: <token-from-cookie>

{"name":"Electronics","description":"Electronic accessories"}
```
Create a product (use the category ID returned above):
```http
POST /api/products
Content-Type: application/json
Cookie: JSESSIONID=<admin-session>
X-XSRF-TOKEN: <token-from-cookie>

{"name":"Wireless Mouse","description":"USB wireless mouse","price":599.00,"inventory":20,"enabled":true,"category":{"id":1}}
```
Create a privileged account (SUPER_ADMIN session required):
```http
POST /api/users
Content-Type: application/json
Cookie: JSESSIONID=<super-admin-session>
X-XSRF-TOKEN: <token-from-cookie>

{"name":"Store Admin","email":"store-admin@example.com","password":"choose-a-strong-password","role":"ADMIN"}
```
Add to cart:
```http
POST /api/cart/items
Content-Type: application/json

{"userId":1,"productId":1,"quantity":2}
```
Checkout (address must belong to that user):
```http
POST /api/checkout
Content-Type: application/json

{"userId":1,"addressId":1}
```

## Database tables
The JPA entities represent users, products, categories, carts, cart items, addresses, orders and order items. Product inventory is represented by the `inventory` field on `products` in this simplified assignment implementation (rather than a separate inventory entity/table). Roles are represented by the `role` enum field on users. If your marking rubric requires standalone `roles` and `inventory` tables, those need to be normalised into separate entities before submission.

## GitHub deliverable
Create a new GitHub repository, then from this project folder run:
```bash
git init
git add .
git commit -m "Initial product order system"
git branch -M main
git remote add origin YOUR_GITHUB_REPOSITORY_URL
git push -u origin main
```
