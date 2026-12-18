package com.assignment.productorders.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;

@Entity
public class CartItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) private Cart cart;
    @ManyToOne(optional=false) private Product product;
    @Min(1) private int quantity;
    public CartItem() {}
    public CartItem(Cart c, Product p, int q){cart=c;product=p;quantity=q;}
    public Long getId(){return id;} public Cart getCart(){return cart;} public void setCart(Cart v){cart=v;}
    public Product getProduct(){return product;} public void setProduct(Product v){product=v;}
    public int getQuantity(){return quantity;} public void setQuantity(int v){quantity=v;}
}
