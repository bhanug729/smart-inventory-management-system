package com.inventory.product.controller;

import com.inventory.product.dto.ProductRequest;
import com.inventory.product.dto.ProductResponse;
import com.inventory.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    private static final Logger log = LoggerFactory.getLogger(ProductController.class);
    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
        log.info("Received request to create product: {}", request.getName());
        ProductResponse response = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable("id") Long id) {
        log.info("Received request to fetch product with id: {}", id);
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts() {
        log.info("Received request to fetch all products");
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable("id") Long id,
                                                           @Valid @RequestBody ProductRequest request) {
        log.info("Received request to update product with id: {}", id);
        return ResponseEntity.ok(productService.updateProduct(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable("id") Long id) {
        log.info("Received request to delete product with id: {}", id);
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    // Called internally by order-service (via Feign) when an order is placed.
    @PutMapping("/{id}/stock/decrement")
    public ResponseEntity<Void> reduceStock(@PathVariable("id") Long id,
                                             @RequestParam("quantity") Integer quantity) {
        log.info("Received internal request to reduce stock for product id: {} by {}", id, quantity);
        productService.reduceStock(id, quantity);
        return ResponseEntity.ok().build();
    }

    // Called internally by order-service when an order is cancelled, to
    @PutMapping("/{id}/stock/increment")
    public ResponseEntity<Void> increaseStock(@PathVariable("id") Long id,
                                               @RequestParam("quantity") Integer quantity) {
        log.info("Received internal request to increase stock for product id: {} by {}", id, quantity);
        productService.increaseStock(id, quantity);
        return ResponseEntity.ok().build();
    }
}
