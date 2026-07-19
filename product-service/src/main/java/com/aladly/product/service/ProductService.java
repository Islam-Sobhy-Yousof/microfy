package com.aladly.product.service;

import com.aladly.product.dto.ProductRequest;
import com.aladly.product.dto.ProductResponse;
import com.aladly.product.model.Product;
import com.aladly.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;

    public ProductResponse createProduct(ProductRequest request){
        Product product = Product.builder()
                .id(request.id())
                .name(request.name())
                .description(request.description())
                .skuCode(request.skuCode())
                .price(request.price())
                .build();
        Product savedProduct =  productRepository.save(product);
        log.info("Product was created successfully");
        return new ProductResponse(
                savedProduct.getId(),
                savedProduct.getName(),
                savedProduct.getDescription(),
                savedProduct.getPrice(),
                savedProduct.getSkuCode());

    }

    public List<ProductResponse> getAllProducts() {
      return  productRepository.findAll().stream()
                .map(product -> new ProductResponse(
                        product.getId(),
                        product.getName(),
                        product.getDescription(),
                        product.getPrice(),
                        product.getSkuCode()
                ))
                .toList();
    }
}
