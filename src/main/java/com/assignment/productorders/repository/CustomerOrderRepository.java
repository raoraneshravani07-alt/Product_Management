package com.assignment.productorders.repository;
import com.assignment.productorders.model.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CustomerOrderRepository extends JpaRepository<CustomerOrder,Long> { List<CustomerOrder> findByUserId(Long userId); }
