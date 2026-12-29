package com.demo.inventory.dto;

/**
 * Response DTO returned to the caller 
 * Tells the caller if the requested quantity is available.
 */

public record InventoryResponse(
    String skuCode,
    String productName,
    boolean inStock,       // true if available quantity >= requested
    Integer quantity,      // actual stock level (informational)
    Integer price
) {}
