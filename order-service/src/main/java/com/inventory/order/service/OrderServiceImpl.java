package com.inventory.order.service;

import com.inventory.order.Transformer.OrderTransformer;
import com.inventory.order.client.ProductClient;
import com.inventory.order.dto.OrderRequest;
import com.inventory.order.dto.OrderResponse;
import com.inventory.order.dto.ProductDTO;
import com.inventory.order.entity.Order;
import com.inventory.order.enums.OrderStatus;
import com.inventory.order.exception.InsufficientStockException;
import com.inventory.order.exception.OrderNotFoundException;
import com.inventory.order.exception.ProductNotFoundException;
import com.inventory.order.exception.ProductServiceUnavailableException;
import com.inventory.order.repository.OrderRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Orchestrates order placement across service boundaries:
 *   1. Ask product-service (via Feign) whether the product exists and has stock
 *   2. Reserve the stock by calling product-service again
 *   3. Persist the order locally
 * Feign errors are translated into this service's own exception types so
 * callers of order-service never see a raw Feign/HTTP exception.
 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);
    private final OrderRepository orderRepository;
    private final ProductClient productClient;

    @Override
    public OrderResponse createOrder(OrderRequest request) {
        log.info("Creating order for productId: {} quantity: {}", request.getProductId(), request.getQuantity());

        ProductDTO product = fetchProduct(request.getProductId());

        if (product.getQuantityAvailable() < request.getQuantity()) {
            log.error("Insufficient stock for productId: {}. Available: {}, Requested: {}",
                    request.getProductId(), product.getQuantityAvailable(), request.getQuantity());
            throw new InsufficientStockException("Insufficient stock for product: " + product.getName());
        }

        try {
            productClient.reduceStock(request.getProductId(), request.getQuantity());
        } catch (FeignException e) {
            log.error("Failed to reduce stock for productId: {}", request.getProductId(), e);
            throw new ProductServiceUnavailableException("Unable to reserve stock at this time. Please try again.");
        }

        BigDecimal totalPrice = product.getPrice().multiply(BigDecimal.valueOf(request.getQuantity()));

        Order order = OrderTransformer.orderRequestToOrder(request, product, totalPrice);

        Order saved = orderRepository.save(order);
        log.info("Order created successfully with orderNumber: {}", saved.getOrderNumber());
        return OrderTransformer.orderToOrderResponse(saved);
    }

    @Override
    public OrderResponse getOrderById(Long id) {
        log.debug("Fetching order with id: {}", id);
        return OrderTransformer.orderToOrderResponse(findOrderOrThrow(id));
    }

    @Override
    public List<OrderResponse> getAllOrders() {
        log.debug("Fetching all orders");
        return orderRepository.findAll().stream().map(OrderTransformer::orderToOrderResponse).collect(Collectors.toList());
    }

    @Override
    public OrderResponse cancelOrder(Long id) {
        log.info("Cancelling order with id: {}", id);
        Order order = findOrderOrThrow(id);

        if (order.getStatus() == OrderStatus.CANCELLED) {
            log.warn("Order {} is already cancelled", id);
            return OrderTransformer.orderToOrderResponse(order);
        }

        try {
            productClient.increaseStock(order.getProductId(), order.getQuantity());
        } catch (FeignException e) {
            log.error("Failed to restore stock for productId: {}", order.getProductId(), e);
        }

        order.setStatus(OrderStatus.CANCELLED);
        Order updated = orderRepository.save(order);
        log.info("Order cancelled successfully: {}", id);
        return OrderTransformer.orderToOrderResponse(updated);
    }

    private ProductDTO fetchProduct(Long productId) {
        try {
            return productClient.getProductById(productId);
        } catch (FeignException.NotFound e) {
            log.error("Product not found with id: {}", productId);
            throw new ProductNotFoundException("Product not found with id: " + productId);
        } catch (FeignException e) {
            log.error("Product service unavailable while fetching productId: {}", productId, e);
            throw new ProductServiceUnavailableException("Product service is currently unavailable");
        }
    }

    private Order findOrderOrThrow(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Order not found with id: {}", id);
                    return new OrderNotFoundException("Order not found with id: " + id);
                });
    }
}
