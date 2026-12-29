package com.demo.inventory.dto;

public record StockRequest(
    String skuCode,
    int quantity
) {}
