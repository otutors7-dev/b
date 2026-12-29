package com.demo.order.dto;

public record StockRequest(
    String skuCode,
    int quantity
) {}
