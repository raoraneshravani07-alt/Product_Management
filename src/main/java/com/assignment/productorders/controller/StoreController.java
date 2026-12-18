package com.assignment.productorders.controller;

import com.assignment.productorders.dto.*;
import com.assignment.productorders.model.*;
import com.assignment.productorders.service.StoreService;
import com.assignment.productorders.service.UserAccountService;
import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api")
public class StoreController {
 private final StoreService service;
 private final UserAccountService accounts;
 public StoreController(StoreService s,UserAccountService a){service=s;accounts=a;}
 @GetMapping("/products") public List<Product> products(){return service.products();}
 @GetMapping("/categories") public List<Category> categories(){return service.categories();}
 @PostMapping("/categories") public Category addCategory(@Valid @RequestBody Category c){return service.addCategory(c);}
 @PostMapping("/products") public Product addProduct(@Valid @RequestBody Product p){return service.addProduct(p);}
 @PutMapping("/products/{id}") public Product updateProduct(@PathVariable Long id,@Valid @RequestBody Product p){return service.updateProduct(id,p);}
 @PostMapping("/users") public AppUser addUser(@Valid @RequestBody CreateUserRequest u){return accounts.create(u);}
 @GetMapping("/users") public List<AppUser> users(){return service.users();}
 @PutMapping("/users/{id}/role") public AppUser role(@PathVariable Long id,@RequestParam Role role){return service.updateRole(id,role);}
 @PostMapping("/users/{userId}/addresses") public Address address(@PathVariable Long userId,@Valid @RequestBody Address a,Authentication auth){requireOwner(userId,auth);return service.addAddress(userId,a);}
 @GetMapping("/cart/{userId}") public List<CartItem> cart(@PathVariable Long userId,Authentication auth){requireOwner(userId,auth);return service.cart(userId);}
 @PostMapping("/cart/items") public CartItem addCart(@Valid @RequestBody CartRequest r,Authentication auth){requireOwner(r.userId,auth);return service.addCartItem(r);}
 @PutMapping("/cart/items/{itemId}") public CartItem updateCart(@PathVariable Long itemId,@RequestParam int quantity,Authentication auth){requireCartItemOwner(itemId,auth);return service.updateCartItem(itemId,quantity);}
 @DeleteMapping("/cart/items/{itemId}") public void removeCart(@PathVariable Long itemId,Authentication auth){requireCartItemOwner(itemId,auth);service.removeCartItem(itemId);}
 @PostMapping("/checkout") public CustomerOrder checkout(@Valid @RequestBody CheckoutRequest r,Authentication auth){requireOwner(r.userId,auth);return service.checkout(r);}
 @GetMapping("/orders/user/{userId}") public List<CustomerOrder> userOrders(@PathVariable Long userId,Authentication auth){requireOwner(userId,auth);return service.userOrders(userId);}
 @GetMapping("/orders") public List<CustomerOrder> allOrders(){return service.allOrders();}

 private void requireOwner(Long userId,Authentication authentication){
  if(userId==null||!service.userOwns(userId,authentication.getName()))throw new AccessDeniedException("You can only access your own account data.");
 }
 private void requireCartItemOwner(Long itemId,Authentication authentication){
  if(!service.cartItemBelongsToUser(itemId,authentication.getName()))throw new AccessDeniedException("You can only access your own cart.");
 }
}
