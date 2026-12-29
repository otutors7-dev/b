package com.demo.order.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for placing an order.
 * Client sends this JSON body to POST /orders.
 */
public record OrderRequest(
    @NotBlank(message = "SKU code is required")
    String skuCode,

    @NotBlank(message = "Customer name is required")
    String customerName,

    @Min(value = 1, message = "Quantity must be at least 1")
    int quantity
) {}
