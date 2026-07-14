package com.inventory.product.service;

import com.inventory.product.dto.ProductRequest;
import com.inventory.product.dto.ProductResponse;
import com.inventory.product.entity.Product;
import com.inventory.product.exception.DuplicateSkuException;
import com.inventory.product.exception.InsufficientStockException;
import com.inventory.product.exception.ProductNotFoundException;
import com.inventory.product.repository.ProductRepository;
import com.inventory.product.transformer.ProductTransformer;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);
    private final ProductRepository productRepository;

    @Override
    public ProductResponse createProduct(ProductRequest request) {
        log.info("Creating new product with SKU: {}", request.getSku());
        if (productRepository.existsBySku(request.getSku())) {
            log.error("Product creation failed - duplicate SKU: {}", request.getSku());
            throw new DuplicateSkuException("Product with SKU " + request.getSku() + " already exists");
        }
        Product product = ProductTransformer.productRequestToProduct(request);
        Product savedProduct = productRepository.save(product);
        log.info("Product created successfully with id: {}", savedProduct.getId());
        return ProductTransformer.productToProductResponse(savedProduct);
    }

    @Override
    public ProductResponse getProductById(Long id) {
        log.debug("Fetching product with id: {}", id);
        return ProductTransformer.productToProductResponse(findProductOrThrow(id));
    }

    @Override
    public List<ProductResponse> getAllProducts() {
        log.debug("Fetching all products");
        return productRepository.findAll()
                .stream()
                .map(ProductTransformer::productToProductResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        log.info("Updating product with id: {}", id);
        Product product = findProductOrThrow(id);
        product.setName(request.getName());
        product.setCategory(request.getCategory());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setQuantityAvailable(request.getQuantityAvailable());
        product.setReorderLevel(request.getReorderLevel());
        Product updated = productRepository.save(product);
        log.info("Product updated successfully: {}", updated.getId());
        return ProductTransformer.productToProductResponse(updated);
    }

    @Override
    public void deleteProduct(Long id) {
        log.info("Deleting product with id: {}", id);
        Product product = findProductOrThrow(id);
        productRepository.delete(product);
        log.info("Product deleted successfully: {}", id);
    }

    @Override
    @Transactional
    public void reduceStock(Long id, Integer quantity) {
        log.info("Reducing stock for product id: {} by quantity: {}", id, quantity);
        Product product = findProductOrThrow(id);
        if (product.getQuantityAvailable() < quantity) {
            log.error("Insufficient stock for product id: {}. Available: {}, Requested: {}",
                    id, product.getQuantityAvailable(), quantity);
            throw new InsufficientStockException("Insufficient stock for product: " + product.getName());
        }
        product.setQuantityAvailable(product.getQuantityAvailable() - quantity);
        productRepository.save(product);
        log.info("Stock reduced for product id: {}. New quantity: {}", id, product.getQuantityAvailable());
    }

    @Override
    @Transactional
    public void increaseStock(Long id, Integer quantity) {
        log.info("Increasing stock for product id: {} by quantity: {}", id, quantity);
        Product product = findProductOrThrow(id);
        product.setQuantityAvailable(product.getQuantityAvailable() + quantity);
        productRepository.save(product);
        log.info("Stock increased for product id: {}. New quantity: {}", id, product.getQuantityAvailable());
    }

    private Product findProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Product not found with id: {}", id);
                    return new ProductNotFoundException("Product not found with id: " + id);
                });
    }
}
