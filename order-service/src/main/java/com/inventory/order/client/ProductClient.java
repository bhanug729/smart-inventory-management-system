package com.inventory.order.client;

import com.inventory.order.dto.ProductDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Declarative REST client for product-service. Spring Cloud OpenFeign
 * resolves "product-service" through Eureka and load-balances between
 * instances automatically - no hardcoded host/port anywhere.
 */
@FeignClient(name = "product-service")
public interface ProductClient {

    @GetMapping("/api/products/{id}")
    ProductDTO getProductById(@PathVariable("id") Long id);

    @PutMapping("/api/products/{id}/stock/decrement")
    void reduceStock(@PathVariable("id") Long id, @RequestParam("quantity") Integer quantity);

    @PutMapping("/api/products/{id}/stock/increment")
    void increaseStock(@PathVariable("id") Long id, @RequestParam("quantity") Integer quantity);
}
