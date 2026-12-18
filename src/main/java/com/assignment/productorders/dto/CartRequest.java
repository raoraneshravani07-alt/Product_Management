package com.assignment.productorders.dto;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
public class CartRequest {
 @NotNull public Long userId;
 @NotNull public Long productId;
 @Min(1) public int quantity;
}
