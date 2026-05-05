package com.example.ecommerce.dto.product;

import lombok.Data;

import java.util.List;

@Data
public class ProductResponseDto {
    List<ProductItemsDto>  products;
    int productCount;
    int pageNumber;
    int totalPage;
    Boolean hasNext;
}
