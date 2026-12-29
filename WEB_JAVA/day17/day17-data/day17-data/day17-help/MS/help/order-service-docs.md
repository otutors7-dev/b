# Order Microservice (`order-service`) — API & Implementation Guide

## 1. Service Overview
* **Service Name (`spring.application.name`):** `order-service`
* **Default Port:** `9090`
* **Database:** `order_db` (`orders` table)
* **Base Path:** `/orders`
* **Role:** Acts as the **REST Client** to `inventory-service` (via OpenFeign or `RestClient`), orchestrating stock verification, order persistence, and stock deduction.

---

## 2. Order Placement Workflow

When `POST /orders` is invoked, `OrderService.placeOrder(request)` executes the following sequence:

1. **Check Stock (`Order MS → Inventory MS`):** Calls `GET /inventory/check/{skuCode}/{quantity}` (or `POST /inventory/check-bulk` for multi-item orders).
2. **Branch on Availability:**
   * **If In Stock:**
     1. Saves the `Order` entity in `order_db` with status `OrderStatus.CONFIRMED`.
     2. Calls `PUT /inventory/deduct` on `inventory-service` to decrement stock.
     3. Returns `OrderResponse` with HTTP **`201 Created`**.
   * **If Out of Stock:**
     1. Records/builds `OrderResponse` with status `OrderStatus.OUT_OF_STOCK` (or raises a custom exception depending on business rules).
     2. Returns `OrderResponse` with HTTP **`200 OK`** so the client can inspect the stock failure reason without treating it as a server crash.

---

## 3.  `OrderController.java`

```java
package com.demo.order.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.demo.order.dto.OrderRequest;
import com.demo.order.dto.OrderResponse;
import com.demo.order.entity.OrderStatus;
import com.demo.order.service.OrderService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * POST /orders
     *
     * Internally calls Inventory Service to verify stock availability
     * before persisting the order and deducting inventory.
     *
     * Returns:
     *  - 201 Created when OrderStatus is CONFIRMED
     *  - 200 OK when OrderStatus is OUT_OF_STOCK (with failure reason in body)
     */
    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(@RequestBody @Valid OrderRequest request) {
        OrderResponse orderResponse = orderService.placeOrder(request);

        HttpStatus status = orderResponse.getStatus() == OrderStatus.CONFIRMED
                ? HttpStatus.CREATED
                : HttpStatus.OK;

        return ResponseEntity.status(status).body(orderResponse);
    }

    /**
     * GET /orders
     *
     * Retrieves all placed orders.
     */
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    /**
     * GET /orders/{id}
     *
     * Retrieves details of a specific order by its ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }
}
```

---

## 4. REST API Reference

| Method | Endpoint (via Gateway `:8085`) | Parameters / Request Body | Status Codes | Description |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/orders` | Body: `OrderRequest` (validated with `@Valid`) | `201 Created` / `200 OK` / `400 Bad Request` | Verifies stock, creates order, and deducts inventory. |
| `GET` | `/orders` | None | `200 OK` | Lists all orders in `order_db`. |
| `GET` | `/orders/{id}` | Path: `id` (`Long`) | `200 OK` / `404 Not Found` | Fetches a single order by ID. |

---

## 5. Sample Request & Response Payloads

### Place an Order (`POST /orders`)
* **Request:** `POST http://localhost:8085/orders`
  ```json
  {
    "skuCode": "SKU-001",
    "quantity": 2,
    "price": 499.99
  }
  ```
* **Confirmed Response (`201 Created`):**
  ```json
  {
    "orderId": 101,
    "skuCode": "SKU-001",
    "quantity": 2,
    "status": "CONFIRMED",
    "message": "Order placed successfully"
  }
  ```
* **Out-of-Stock Response (`200 OK`):**
  ```json
  {
    "orderId": null,
    "skuCode": "SKU-001",
    "quantity": 50,
    "status": "OUT_OF_STOCK",
    "message": "Insufficient stock available for SKU-001"
  }
  ```
