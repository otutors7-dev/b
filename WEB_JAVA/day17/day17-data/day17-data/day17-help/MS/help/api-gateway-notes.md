# API Gateway in Spring Cloud (`spring-cloud-gateway`)

A complete study and implementation guide for building a reactive, non-blocking **API Gateway** using **Spring Cloud Gateway**, **Spring WebFlux (Netty)**, and **Netflix Eureka** service discovery.

---

## 1. Why Use an API Gateway?

### Without an API Gateway
* Frontend/mobile clients must know the exact hostnames and ports of every microservice (`8080`, `9090`, etc.).
* Security (JWT validation), CORS, rate limiting, and logging must be duplicated across every microservice.
* Internal network topology is directly exposed to external clients, creating tight coupling.

### With an API Gateway
* **Single Entry Point:** All external client requests enter through one unified endpoint (e.g., `http://localhost:8085`).
* **Dynamic Routing & Load Balancing:** Routes incoming paths (`/orders/**`, `/inventory/**`) to backend microservices discovered dynamically via Eureka (`lb://service-name`).
* **Centralized Cross-Cutting Concerns:** Handles authentication (JWT/OAuth2), request filtering, rate limiting, circuit breaking, and centralized logging in one place.

```text
Client (React / Postman)
        │
        ▼  http://localhost:8085/orders
┌───────────────────────┐
│  Spring Cloud Gateway │ ──► Queries Eureka Registry
│   (WebFlux / Netty)   │ ──► Applies Filters (Auth, Logging)
└───────┬───────┬───────┘
        │       │
        │       └─────────────────────┐
        ▼ lb://order-service          ▼ lb://inventory-service
┌───────────────┐             ┌───────────────────┐
│ Order Service │             │ Inventory Service │
│   Port 9090   │             │     Port 8080     │
└───────────────┘             └───────────────────┘
```

---

## 2. Architecture & Technology Stack

| Component | Technology | Role |
| :--- | :--- | :--- |
| **Gateway Framework** | Spring Cloud Gateway | Declarative and programmatic route matching, predicates, and filters. |
| **Reactive Engine** | Spring WebFlux (Project Reactor) | Non-blocking, event-loop request processing for high concurrency. |
| **Embedded Server** | Netty | Default non-blocking server runtime (replaces Tomcat in WebFlux apps). |
| **Service Discovery** | Spring Cloud Netflix Eureka Client | Resolves `lb://SERVICE-NAME` URIs dynamically without hardcoded ports. |

> **Important  Rule:** Spring Cloud Gateway is built on **Spring WebFlux (Reactive)**. Do **not** include `spring-boot-starter-web` (Spring MVC / Tomcat) in the API Gateway's `pom.xml`, or startup will fail due to conflicting web stacks.

---

## 3. Development Steps: Building the API Gateway

### Step 1: Create the Spring Boot Project
* Project Name: `api-gateway`
* Required Dependencies:
  * `spring-cloud-starter-gateway-server-webflux` (or `spring-cloud-starter-gateway`)
  * `spring-cloud-starter-netflix-eureka-client`
  * `spring-boot-starter-webflux`
  * `spring-boot-devtools` (optional)

### Step 2: Configure `application.properties`
Set the gateway port, register with Eureka, and define route mappings using `id`, `uri` (`lb://...`), and `predicates`:

```properties
spring.application.name=api-gateway
server.port=8085

# Register API Gateway with Eureka Server
eureka.client.serviceUrl.defaultZone=http://localhost:8761/eureka/
eureka.instance.prefer-ip-address=true

# Route 0: Inventory Service
spring.cloud.gateway.server.webflux.routes[0].id=inventory-service
spring.cloud.gateway.server.webflux.routes[0].uri=lb://inventory-service
spring.cloud.gateway.server.webflux.routes[0].predicates[0]=Path=/inventory/**

# Route 1: Order Service
spring.cloud.gateway.server.webflux.routes[1].id=order-service
spring.cloud.gateway.server.webflux.routes[1].uri=lb://order-service
spring.cloud.gateway.server.webflux.routes[1].predicates[0]=Path=/orders/**
```



---

## 4. Key Gateway Building Blocks

1. **Route:** The basic building block consisting of a unique **ID**, a destination **URI** (`lb://service-name`), a collection of **Predicates**, and a collection of **Filters**.
2. **Predicate:** Matches incoming HTTP request attributes (such as `Path=/orders/**`, `Method=GET,POST`, or `Header=Authorization, Bearer .*`). If all predicates match, the route is selected.
3. **Filter (`GatewayFilter` / `GlobalFilter`):** Intercepts requests before forwarding to downstream services (pre-filter) and responses before returning to the client (post-filter)—ideal for JWT validation, header injection, or logging.

---

## 5. Startup & Testing Sequence

1. **Start Eureka Server** (`http://localhost:8761`) and verify it is running.
2. **Start Business Microservices** (`inventory-service` on `8080`, `order-service` on `9090`) and verify they appear on the Eureka dashboard.
3. **Start API Gateway** (`8085`) and confirm `API-GATEWAY` registers in Eureka.
4. **Test Routing via Gateway (`8085`) in Postman / Browser:**
   * **Inventory Check:** `GET http://localhost:8085/inventory/check/SKU-001/2` → routes to `inventory-service`.
   * **Place Order:** `POST http://localhost:8085/orders` → routes to `order-service` (which internally calls `inventory-service`).
   * **Fetch Orders:** `GET http://localhost:8085/orders` → routes to `order-service`.
