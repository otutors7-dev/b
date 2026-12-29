# E-Commerce Microservices Architecture & Development Guide

A complete end-to-end architectural and implementation guide for building a Spring Boot & Spring Cloud E-Commerce microservices ecosystem featuring **Service Discovery (Eureka)**, **Declarative Inter-Service Communication (OpenFeign & RestClient)**, and a **Reactive API Gateway**.

---

## 1. System Architecture & Service Topology

Instead of a tightly coupled monolith, the application is decomposed into independent, self-contained microservices—each owning its own database and communicating via REST APIs.

```text
                        ┌─────────────────────────┐
                        │   Client / Frontend     │
                        │   (Swagger / Postman)   │
                        └────────────┬────────────┘
                                     │ HTTP Requests
                                     ▼
                        ┌─────────────────────────┐
                        │   API Gateway Service   │
                        │ (Spring Cloud Gateway)  │
                        │       Port: 8085        │
                        └──────┬───────────┬──────┘
                               │           │
          ┌────────────────────┘           └────────────────────┐
          │ lb://order-service                       lb://inventory-service
          ▼                                                     ▼
┌───────────────────┐     OpenFeign / RestClient      ┌───────────────────────┐
│   Order Service   │ ──────────────────────────────► │   Inventory Service   │
│    Port: 9090     │   1. Check Stock                │      Port: 8080       │
│  (DB: order_db)   │   2. Deduct Stock               │  (DB: inventory_db)   │
└─────────┬─────────┘                                 └───────────┬───────────┘
          │                                                       │
          └──────────────────────┐         ┌──────────────────────┘
                                 │         │ Heartbeats & Registration
                                 ▼         ▼
                        ┌─────────────────────────┐
                        │  Service Registry       │
                        │  (Netflix Eureka)       │
                        │       Port: 8761        │
                        └─────────────────────────┘
```

### Core Architectural Principles
* **Database per Service:** `inventory-service` uses `inventory_db` and `order-service` uses `order_db`—no shared tables or cross-database joins.
* **Service Registry & Discovery:** Microservices register dynamically with **Netflix Eureka** using logical names (`spring.application.name`), eliminating hardcoded `host:port` URLs.
* **Client-Side Load Balancing:** Spring Cloud LoadBalancer automatically distributes inter-service requests across healthy instances (Round-Robin by default).
* **Single Entry Point (API Gateway):** Clients communicate exclusively with **Spring Cloud Gateway**, which handles routing, load balancing, and cross-cutting concerns.

---

## 2. Step-by-Step Development Sequence

### Step 1: Build the Service Registry (`service-registry`)
1. Create a Spring Boot project with **`spring-cloud-starter-netflix-eureka-server`**.
2. Annotate the main application class with `@EnableEurekaServer`.
3. Configure `application.properties`:
   ```properties
   spring.application.name=service-registry
   server.port=8761

   # Do not register the Eureka server with itself
   eureka.client.register-with-eureka=false
   eureka.client.fetch-registry=false
   ```
4. Start the application and verify the dashboard at `http://localhost:8761`.

---

### Step 2: Build the Inventory Service (`inventory-service`)
1. Create a Spring Boot project with **Spring Web**, **Spring Data JPA**, **MySQL Driver**, **Validation**, **Lombok**, **SpringDoc OpenAPI (Swagger)**, and **Eureka Discovery Client**.
2. Configure `application.properties`:
   ```properties
   spring.application.name=inventory-service
   server.port=8080

   spring.datasource.url=jdbc:mysql://localhost:3306/inventory_db?createDatabaseIfNotExist=true
   spring.datasource.username=root
   spring.datasource.password=your_password
   spring.jpa.hibernate.ddl-auto=update

   eureka.client.serviceUrl.defaultZone=http://localhost:8761/eureka/
   eureka.instance.prefer-ip-address=true
   ```
3. Implement `InventoryItem` entity, `InventoryRepository`, `InventoryServiceImpl`, DTOs (`InventoryResponse`, `StockRequest`), and `InventoryController` (see `inventory-service-docs.md`).
4. Optionally seed sample SKU records on startup using a `CommandLineRunner` bean.

---

### Step 3: Build the Order Service (`order-service`)
1. Create a Spring Boot project with **Spring Web**, **Spring Data JPA**, **MySQL Driver**, **Validation**, **Lombok**, **OpenFeign**, and **Eureka Discovery Client**.
2. Configure `application.properties`:
   ```properties
   spring.application.name=order-service
   server.port=9090

   spring.datasource.url=jdbc:mysql://localhost:3306/order_db?createDatabaseIfNotExist=true
   spring.datasource.username=root
   spring.datasource.password=your_password
   spring.jpa.hibernate.ddl-auto=update

   eureka.client.serviceUrl.defaultZone=http://localhost:8761/eureka/
   eureka.instance.prefer-ip-address=true
   ```
3. Implement `Order` entity, `OrderStatus` enum (`CONFIRMED`, `OUT_OF_STOCK`, etc.), `OrderRepository`, `OrderService`, DTOs (`OrderRequest`, `OrderResponse`), and `OrderController` (see `order-service-docs.md`).

---

### Step 4: Configure Inter-Service Communication (Order → Inventory)

#### Option A: Declarative HTTP Client with Spring Cloud OpenFeign (Recommended)
OpenFeign eliminates boilerplate HTTP client code by generating runtime proxies from a Java interface.

1. Add `@EnableFeignClients` on `OrderServiceApplication`.
2. Create `InventoryClient.java` matching the exact paths and signatures in `InventoryController`:
   ```java
   package com.demo.order.client;

   import java.util.List;
   import org.springframework.cloud.openfeign.FeignClient;
   import org.springframework.web.bind.annotation.GetMapping;
   import org.springframework.web.bind.annotation.PathVariable;
   import org.springframework.web.bind.annotation.PostMapping;
   import org.springframework.web.bind.annotation.PutMapping;
   import org.springframework.web.bind.annotation.RequestBody;

   import com.demo.order.dto.InventoryResponse;
   import com.demo.order.dto.StockRequest;

   @FeignClient(name = "inventory-service", path = "/inventory")
   public interface InventoryClient {

       @GetMapping("/check/{skuCode}/{quantity}")
       InventoryResponse checkStock(
               @PathVariable("skuCode") String skuCode,
               @PathVariable("quantity") int quantity
       );

       @PostMapping("/check-bulk")
       List<InventoryResponse> findStockBulk(@RequestBody List<String> skuCodes);

       @PutMapping("/deduct")
       InventoryResponse deductStock(@RequestBody StockRequest request);
   }
   ```

#### Option B: Programmatic Synchronous Client with `RestClient` (Spring Framework 6.1+)
Since `RestTemplate` is in maintenance/deprecated mode in newer Spring versions, use `RestClient` with `@LoadBalanced` when building programmatic HTTP calls:
```java
@Configuration
public class AppConfig {

    @Bean
    @LoadBalanced
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    public RestClient inventoryRestClient(RestClient.Builder builder) {
        return builder
                .baseUrl("http://inventory-service")
                .build();
    }
}
```

---

### Step 5: Build the Reactive API Gateway (`api-gateway`)
1. Create a Spring Boot project with **`spring-cloud-starter-gateway-server-webflux`** (or `spring-cloud-starter-gateway`), **`spring-cloud-starter-netflix-eureka-client`**, and **`spring-boot-starter-webflux`** (runs on Netty).
2. Configure `application.properties` to route traffic dynamically via Eureka (`lb://`):
   ```properties
   spring.application.name=api-gateway
   server.port=8085

   eureka.client.serviceUrl.defaultZone=http://localhost:8761/eureka/

   # Route 1: Inventory Service
   spring.cloud.gateway.server.webflux.routes[0].id=inventory-service
   spring.cloud.gateway.server.webflux.routes[0].uri=lb://inventory-service
   spring.cloud.gateway.server.webflux.routes[0].predicates[0]=Path=/inventory/**

   # Route 2: Order Service
   spring.cloud.gateway.server.webflux.routes[1].id=order-service
   spring.cloud.gateway.server.webflux.routes[1].uri=lb://order-service
   spring.cloud.gateway.server.webflux.routes[1].predicates[0]=Path=/orders/**
   ```

---

## 3. Startup & End-to-End Verification Sequence

Start services in the following order so registration and routing resolve cleanly:

1. **Start `service-registry` (Port `8761`):** Confirm Eureka dashboard loads at `http://localhost:8761`.
2. **Start `inventory-service` (Port `8080`):** Refresh Eureka dashboard and verify `INVENTORY-SERVICE` appears.
3. **Start `order-service` (Port `9090`):** Refresh Eureka dashboard and verify `ORDER-SERVICE` appears.
4. **Start `api-gateway` (Port `8085`):** Verify `API-GATEWAY` registers with Eureka.
5. **Test Through API Gateway (Port `8085`):**
   * Check stock: `GET http://localhost:8085/inventory/check/SKU-001/2`
   * Place order: `POST http://localhost:8085/orders`
   * Verify order list: `GET http://localhost:8085/orders`
6. **Test Client-Side Load Balancing:**
   * Launch a second instance of `inventory-service` on port `8081`:
     ```bash
     java -jar -Dserver.port=8081 inventory-service-0.0.1-SNAPSHOT.jar
     ```
   * Confirm 2 instances of `INVENTORY-SERVICE` appear in Eureka, send multiple `POST /orders` requests, and stop one instance to verify fault-tolerant routing.
