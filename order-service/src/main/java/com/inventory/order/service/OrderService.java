package com.inventory.order.service;

import com.inventory.order.dto.OrderRequest;
import com.inventory.order.dto.OrderResponse;

import java.util.List;

public interface OrderService {
    OrderResponse createOrder(OrderRequest request);
    OrderResponse getOrderById(Long id);
    List<OrderResponse> getAllOrders();
    OrderResponse cancelOrder(Long id);
}
