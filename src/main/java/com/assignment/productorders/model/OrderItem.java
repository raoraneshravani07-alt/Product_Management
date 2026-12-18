package com.assignment.productorders.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity @Table(name="order_items")
public class OrderItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) private CustomerOrder order;
    @ManyToOne(optional=false) private Product product;
    private int quantity;
    private BigDecimal unitPrice;
    public OrderItem() {}
    public OrderItem(CustomerOrder o, Product p, int q, BigDecimal price){order=o;product=p;quantity=q;unitPrice=price;}
}
