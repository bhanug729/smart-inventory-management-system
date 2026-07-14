package com.inventory.order.Transformer;

import com.inventory.order.dto.OrderRequest;
import com.inventory.order.dto.OrderResponse;
import com.inventory.order.dto.ProductDTO;
import com.inventory.order.entity.Order;
import com.inventory.order.enums.OrderStatus;

import java.math.BigDecimal;
import java.util.UUID;

public class OrderTransformer {

    public static Order orderRequestToOrder(OrderRequest orderRequest, ProductDTO product, BigDecimal totalPrice) {
        return Order.builder()
                .orderNumber("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .productId(product.getId())
                .productName(product.getName())
                .quantity(orderRequest.getQuantity())
                .totalPrice(totalPrice)
                .customerName(orderRequest.getCustomerName())
                .customerEmail(orderRequest.getCustomerEmail())
                .shippingAddress(orderRequest.getShippingAddress())
                .status(OrderStatus.CONFIRMED)
                .build();
    }

    public static OrderResponse orderToOrderResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .productId(order.getProductId())
                .productName(order.getProductName())
                .quantity(order.getQuantity())
                .totalPrice(order.getTotalPrice())
                .customerName(order.getCustomerName())
                .customerEmail(order.getCustomerEmail())
                .shippingAddress(order.getShippingAddress())
                .status(order.getStatus())
                .orderDate(order.getOrderDate())
                .build();
    }
}
