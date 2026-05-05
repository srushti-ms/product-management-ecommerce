package com.example.ecommerce.dto.cart;
import lombok.Data;

import java.util.List;

@Data
public class CartResponseDto {
    List<CartItemDto> cartItems;
    int productCount;
    int pageNumber;
    int totalPage;
    Boolean hasNext;
}
