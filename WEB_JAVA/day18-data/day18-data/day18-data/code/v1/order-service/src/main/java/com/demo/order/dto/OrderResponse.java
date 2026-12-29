package com.demo.order.dto;

import com.demo.order.entity.OrderStatus;

/**
 * Response DTO returned after placing or retrieving an order.
 */
public record OrderResponse(
    String orderNumber, // Human-readable reference like "ORD-1234"
    String skuCode,
    String productName,
    String customerName,
    int quantity,
    double totalPrice,
    OrderStatus status
) {}
