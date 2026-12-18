package com.assignment.productorders.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name="orders")
public class CustomerOrder {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) private AppUser user;
    @ManyToOne(optional=false) private Address address;
    private BigDecimal total;
    private LocalDateTime createdAt=LocalDateTime.now();
    @Enumerated(EnumType.STRING) private OrderStatus status=OrderStatus.PLACED;
    public CustomerOrder() {}
    public CustomerOrder(AppUser u, Address a, BigDecimal t){user=u;address=a;total=t;}
    public Long getId(){return id;} public AppUser getUser(){return user;} public Address getAddress(){return address;}
    public BigDecimal getTotal(){return total;} public LocalDateTime getCreatedAt(){return createdAt;}
    public OrderStatus getStatus(){return status;}
}
