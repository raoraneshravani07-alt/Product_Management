package com.assignment.productorders.dto;
import jakarta.validation.constraints.NotNull;
public class CheckoutRequest {
 @NotNull public Long userId;
 @NotNull public Long addressId;
}
