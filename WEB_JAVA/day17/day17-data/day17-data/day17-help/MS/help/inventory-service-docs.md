# Inventory Microservice (`inventory-service`) — API & Implementation Guide

## 1. Service Overview
* **Service Name (`spring.application.name`):** `inventory-service`
* **Default Port:** `8080`
* **Database:** `inventory_db` (`inventory` table)
* **Base Path:** `/inventory`
* **Role:** Acts as the **REST Server** responsible for querying item availability (single SKU and bulk) and deducting stock quantities when orders are confirmed.

---

## 2.  `InventoryController.java`

>

```java
package com.demo.inventory.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.demo.inventory.dto.InventoryResponse;
import com.demo.inventory.dto.StockRequest;
import com.demo.inventory.service.InventoryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    /**
     * GET /inventory/check/{skuCode}/{quantity}
     * Example: GET /inventory/check/SKU-001/2
     *
     * Checks whether the requested quantity is available for a single SKU.
     */
    @GetMapping("/check/{skuCode}/{quantity}")
    public ResponseEntity<InventoryResponse> checkStock(
            @PathVariable String skuCode,
            @PathVariable int quantity) {

        return ResponseEntity.ok(inventoryService.checkStock(skuCode, quantity));
    }

    /**
     * POST /inventory/check-bulk
     * Example Body: ["SKU-001", "SKU-002", "SKU-003"]
     *
     * Fetches stock availability for multiple SKUs in a single network round-trip.
     */
    @PostMapping("/check-bulk")
    public ResponseEntity<List<InventoryResponse>> findStockBulk(
            @RequestBody List<String> skuCodes) {

        return ResponseEntity.ok(inventoryService.checkStockBulk(skuCodes));
    }

    /**
     * PUT /inventory/deduct
     * Example Body: { "skuCode": "SKU-001", "quantity": 2 }
     *
     * Deducts stock after an order is confirmed by Order Service.
     */
    @PutMapping("/deduct")
    public ResponseEntity<InventoryResponse> deductStock(
            @RequestBody @Valid StockRequest request) {

        return ResponseEntity.ok(inventoryService.deductStock(request));
    }
}
```

---

## 3. REST API Reference

| Method | Endpoint (via Gateway `:8085`) | Parameters / Request Body | Success Status | Description |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/inventory/check/{skuCode}/{quantity}` | Path: `skuCode` (`String`), `quantity` (`int`) | `200 OK` | Checks stock availability for one SKU. |
| `POST` | `/inventory/check-bulk` | Body: `["SKU-001", "SKU-002"]` | `200 OK` | Batch lookup of stock status for multiple SKUs. |
| `PUT` | `/inventory/deduct` | Body: `{"skuCode": "SKU-001", "quantity": 2}` | `200 OK` | Decrements available stock after order confirmation. |

---

## 4. Sample Request & Response Payloads

### Check Single SKU Stock
* **Request:** `GET http://localhost:8085/inventory/check/SKU-001/2`
* **Response (`200 OK`):**
  ```json
  {
    "skuCode": "SKU-001",
    "availableQuantity": 15,
    "inStock": true
  }
  ```

### Bulk Stock Lookup
* **Request:** `POST http://localhost:8085/inventory/check-bulk`
  ```json
  ["SKU-001", "SKU-002"]
  ```
* **Response (`200 OK`):**
  ```json
  [
    {
      "skuCode": "SKU-001",
      "availableQuantity": 15,
      "inStock": true
    },
    {
      "skuCode": "SKU-002",
      "availableQuantity": 0,
      "inStock": false
    }
  ]
  ```

### Deduct Stock
* **Request:** `PUT http://localhost:8085/inventory/deduct`
  ```json
  {
    "skuCode": "SKU-001",
    "quantity": 2
  }
  ```
* **Response (`200 OK`):**
  ```json
  {
    "skuCode": "SKU-001",
    "availableQuantity": 13,
    "inStock": true
  }
  ```
