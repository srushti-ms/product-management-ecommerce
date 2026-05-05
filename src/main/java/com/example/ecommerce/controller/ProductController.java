package com.example.ecommerce.controller;

import com.example.ecommerce.dto.product.ProductItemsDto;
import com.example.ecommerce.dto.product.ProductResponseDto;
import com.example.ecommerce.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/product")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService){
        this.productService = productService;
    }

    @GetMapping("/all")
    ResponseEntity<ProductResponseDto> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        ProductResponseDto response = productService.getAllProducts(page, size);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/add")
    ResponseEntity<List<ProductItemsDto>> addProduct(@RequestBody List<ProductItemsDto> request){
        List<ProductItemsDto> response = productService.addProducts(request);
        return ResponseEntity.ok(response);
    }

//    @PutMapping("/cart/{product_id")
//    ResponseEntity<ProductItemsDto> addProductsToCart(@RequestBody ProductItemsDto){
//        try{
//            productService.
//
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//    }





}
