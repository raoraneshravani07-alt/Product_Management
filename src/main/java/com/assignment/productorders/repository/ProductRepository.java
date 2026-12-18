package com.assignment.productorders.repository;
import com.assignment.productorders.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ProductRepository extends JpaRepository<Product,Long> {}
