package com.example.ecommerce.service;

import com.example.ecommerce.dto.product.ProductItemsDto;
import com.example.ecommerce.dto.product.ProductResponseDto;
import com.example.ecommerce.entity.Product;
import com.example.ecommerce.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository){
        this.productRepository = productRepository;
    }

    public ProductResponseDto getAllProducts(int page, int size){
        Page<Product> productPage = productRepository.findAll(PageRequest.of(page, size));

        List<ProductItemsDto> items = productPage.getContent().stream()
                .map(this::mapToDto)
                .toList();

        ProductResponseDto response = new ProductResponseDto();
        response.setProducts(items);
        response.setProductCount(productPage.getNumberOfElements());
        response.setHasNext(productPage.hasNext());
        response.setTotalPage(productPage.getTotalPages());
        response.setPageNumber(productPage.getNumber());

        return response;

    }

    public ProductItemsDto mapToDto(Product product){
        ProductItemsDto item = new ProductItemsDto();
        item.setProductId(product.getProductId());
        item.setProductName(product.getProductName());
        item.setPrice(product.getPrice());
        item.setStock(product.getStock());

        return item;
    }

    public List<ProductItemsDto> addProducts(List<ProductItemsDto> request){
        List<Product> products = request.stream()
                .map(dto -> {
                    Product p = new Product();
                    p.setProductId(dto.getProductId());
                    p.setProductName(dto.getProductName());
                    p.setPrice(dto.getPrice());
                    p.setStock(dto.getStock());
                    return p;
                })
                .toList();

        List<Product> savedProducts = productRepository.saveAll(products);

        return savedProducts.stream()
                .map(this::mapToDto)
                .toList();
    }

    public ProductItemsDto saveProduct(ProductItemsDto dto){
        Product product = new Product();
        product.setProductId(dto.getProductId());
        product.setProductName(dto.getProductName());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());

        Product saved = productRepository.save(product);

        ProductItemsDto response = new ProductItemsDto();
        response.setProductId(saved.getProductId());
        response.setProductName(saved.getProductName());
        response.setPrice(saved.getPrice());
        response.setStock(saved.getStock());

        return response;
    }




}
