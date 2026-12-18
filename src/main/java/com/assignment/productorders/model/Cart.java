package com.assignment.productorders.model;

import jakarta.persistence.*;

@Entity
public class Cart {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @OneToOne(optional=false) private AppUser user;
    public Cart() {} public Cart(AppUser user){this.user=user;}
    public Long getId(){return id;} public AppUser getUser(){return user;}
}
