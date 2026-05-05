package com.example.ecommerce.dto.product;

import lombok.Data;

@Data
public class ProductItemsDto {
    private Long productId;
    private String productName;
    private Double price;
    private int stock;
}
