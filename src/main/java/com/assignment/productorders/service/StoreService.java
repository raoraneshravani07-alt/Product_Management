package com.assignment.productorders.service;

import com.assignment.productorders.dto.*;
import com.assignment.productorders.exception.ResourceNotFoundException;
import com.assignment.productorders.model.*;
import com.assignment.productorders.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;

@Service
public class StoreService {
 private final ProductRepository products; private final CategoryRepository categories; private final AppUserRepository users;
 private final AddressRepository addresses; private final CartRepository carts; private final CartItemRepository cartItems;
 private final CustomerOrderRepository orders; private final OrderItemRepository orderItems;
 public StoreService(ProductRepository p, CategoryRepository c, AppUserRepository u, AddressRepository a, CartRepository ca,
 CartItemRepository ci, CustomerOrderRepository o, OrderItemRepository oi){products=p;categories=c;users=u;addresses=a;carts=ca;cartItems=ci;orders=o;orderItems=oi;}
 private <T> T required(Optional<T> value,String what){return value.orElseThrow(()->new ResourceNotFoundException(what+" not found"));}
 public List<Product> products(){return products.findAll().stream().filter(Product::isEnabled).toList();}
 public List<Category> categories(){return categories.findAll();}
 public List<AppUser> users(){return users.findAll();}
 public List<CustomerOrder> allOrders(){return orders.findAll();}
 public Category addCategory(Category c){return categories.save(c);}
 public Product addProduct(Product p){if(p.getCategory()!=null)p.setCategory(required(categories.findById(p.getCategory().getId()),"Category"));return products.save(p);}
 public Product updateProduct(Long id,Product input){Product p=required(products.findById(id),"Product");p.setName(input.getName());p.setDescription(input.getDescription());p.setPrice(input.getPrice());p.setInventory(input.getInventory());p.setEnabled(input.isEnabled());if(input.getCategory()!=null)p.setCategory(required(categories.findById(input.getCategory().getId()),"Category"));return products.save(p);}
 public boolean userOwns(Long userId,String email){return users.findByEmailIgnoreCase(email).map(u->u.getId().equals(userId)).orElse(false);}
 public boolean cartItemBelongsToUser(Long itemId,String email){return users.findByEmailIgnoreCase(email).map(u->cartItems.existsByIdAndCart_User_Id(itemId,u.getId())).orElse(false);}
 public AppUser updateRole(Long id,Role role){AppUser u=required(users.findById(id),"User");u.setRole(role);return users.save(u);}
 public Address addAddress(Long userId,Address a){a.setUser(required(users.findById(userId),"User"));return addresses.save(a);}
 public List<CartItem> cart(Long userId){Cart c=cartFor(userId);return cartItems.findByCartId(c.getId());}
 private Cart cartFor(Long userId){AppUser u=required(users.findById(userId),"User");return carts.findByUserId(userId).orElseGet(()->carts.save(new Cart(u)));}
 public CartItem addCartItem(CartRequest r){Cart c=cartFor(r.userId);Product p=required(products.findById(r.productId),"Product");if(!p.isEnabled())throw new IllegalStateException("Product is disabled");if(r.quantity<1)throw new IllegalStateException("Quantity must be at least 1");CartItem existing=cartItems.findByCartId(c.getId()).stream().filter(i->i.getProduct().getId().equals(p.getId())).findFirst().orElse(null);if(existing!=null){existing.setQuantity(existing.getQuantity()+r.quantity);return cartItems.save(existing);}return cartItems.save(new CartItem(c,p,r.quantity));}
 public CartItem updateCartItem(Long itemId,int quantity){if(quantity<1)throw new IllegalStateException("Quantity must be at least 1");CartItem i=required(cartItems.findById(itemId),"Cart item");i.setQuantity(quantity);return cartItems.save(i);}
 public void removeCartItem(Long itemId){cartItems.deleteById(itemId);}
 @Transactional public CustomerOrder checkout(CheckoutRequest r){Cart c=cartFor(r.userId);Address a=required(addresses.findById(r.addressId),"Address");if(!a.getUser().getId().equals(r.userId))throw new IllegalStateException("Address does not belong to this user");List<CartItem> items=cartItems.findByCartId(c.getId());if(items.isEmpty())throw new IllegalStateException("Cart is empty");
 // Validate every item before changing any stock.
 for(CartItem i:items){Product p=required(products.findById(i.getProduct().getId()),"Product");if(!p.isEnabled())throw new IllegalStateException(p.getName()+" is disabled");if(p.getInventory()<i.getQuantity())throw new IllegalStateException("Insufficient inventory for "+p.getName());}
 BigDecimal total=BigDecimal.ZERO;for(CartItem i:items)total=total.add(i.getProduct().getPrice().multiply(BigDecimal.valueOf(i.getQuantity())));
 CustomerOrder order=orders.save(new CustomerOrder(c.getUser(),a,total));
 for(CartItem i:items){Product p=i.getProduct();p.setInventory(p.getInventory()-i.getQuantity());products.save(p);orderItems.save(new OrderItem(order,p,i.getQuantity(),p.getPrice()));}
 cartItems.deleteByCartId(c.getId());return order;}
 public List<CustomerOrder> userOrders(Long userId){return orders.findByUserId(userId);}
}
