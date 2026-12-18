package com.assignment.productorders.repository;
import com.assignment.productorders.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CartItemRepository extends JpaRepository<CartItem,Long> {
 List<CartItem> findByCartId(Long cartId);
 void deleteByCartId(Long cartId);
 boolean existsByIdAndCart_User_Id(Long id,Long userId);
}
