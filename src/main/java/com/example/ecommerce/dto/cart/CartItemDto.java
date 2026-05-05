package com.example.ecommerce.dto.cart;

import lombok.Data;

@Data
public class CartItemDto {
    private Long productId;
    private String productName;
    private Double Amount;
    private Double TotalAmount;
    private int quantity;
}
