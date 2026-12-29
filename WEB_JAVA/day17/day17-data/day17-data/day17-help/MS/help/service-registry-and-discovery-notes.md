# Service Registry & Discovery in Spring Cloud (Netflix Eureka)

A complete study and implementation guide covering the **Service Registry & Discovery** design pattern, **Client-Side Load Balancing**, and step-by-step **Netflix Eureka** configuration in Spring Boot.

---

## 1. The Problem: Why Hardcoding URLs Fails in Microservices

In a distributed microservices architecture:
* Service instances start, stop, and scale up or down dynamically based on traffic load.
* In containerized and cloud environments (Docker, Kubernetes), instances are  assigned dynamic IP addresses and port numbers.
* Hardcoding `http://localhost:8080/inventory/...` inside another service causes immediate failures whenever an instance moves, scales, or restarts, and provides no load balancing across multiple replicas.

---

## 2. Core Concepts: Registry, Discovery & Load Balancing

| Component / Pattern | Core Question Answered | How It Works |
| :--- | :--- | :--- |
| **Service Registry** (e.g., Netflix Eureka Server) | *Who is alive and where are they?* | A central directory where microservice instances register their logical name (`spring.application.name`), IP, and port on startup, send periodic heartbeats (default: every 30s), and deregister on shutdown. |
| **Service Discovery** (e.g., Eureka Discovery Client) | *Where is `inventory-service`?* | The calling service queries the registry using a logical service name instead of an IP/port to fetch the list of healthy instances. |
| **Client-Side Load Balancing** (Spring Cloud LoadBalancer) | *Which instance should I call?* | Embedded automatically with Eureka Client. The caller selects one instance from the discovered list (Round-Robin by default) *before* sending the HTTP request. |

### Example Registry Table (Eureka)
```text
INVENTORY-SERVICE
 ├── 10.0.1.12:8080  (UP)
 ├── 10.0.1.13:8081  (UP)
 └── 10.0.1.14:8082  (UP)
```

---

## 3. Runtime Execution Flow

1. **Startup & Registration:** `inventory-service` starts up and registers itself with the **Eureka Server** (`http://localhost:8761/eureka/`).
2. **Heartbeat & Eviction:** `inventory-service` sends periodic heartbeats. If an instance crashes and misses heartbeats, Eureka automatically evicts it from the registry.
3. **Service Lookup:** `order-service` needs to check stock and makes a request using the logical service ID:
   ```text
   http://inventory-service/inventory/check/SKU-001/2
   ```
4. **Load Balancing & Execution:** **Spring Cloud LoadBalancer** resolves `inventory-service` to its available instances, picks one (e.g., `10.0.1.12:8080`), and executes the HTTP request.

---

## 4. Development Steps: Eureka Server (Service Registry)

### Step 1: Create the Spring Boot Project
* Project Name: `service-registry`
* Dependency: `spring-cloud-starter-netflix-eureka-server`

### Step 2: Enable Eureka Server
Annotate the main Spring Boot application class with `@EnableEurekaServer`:
```java
@SpringBootApplication
@EnableEurekaServer
public class ServiceRegistryApplication {
    public static void main(String[] args) {
        SpringApplication.run(ServiceRegistryApplication.class, args);
    }
}
```

### Step 3: Configure `application.properties`
Disable self-registration so the standalone Eureka Server does not try to register with itself:
```properties
spring.application.name=service-registry
server.port=8761

# Prevent Eureka Server from registering itself as a client
eureka.client.register-with-eureka=false
eureka.client.fetch-registry=false
```

### Step 4: Verify Dashboard
Run the application and open `http://localhost:8761` in a browser to confirm the Eureka dashboard loads.

---

## 5. Development Steps: Registering Business Microservices (Eureka Clients)

### Step 1: Add Eureka Client Dependency
Add `spring-cloud-starter-netflix-eureka-client` to `pom.xml` in both `inventory-service` and `order-service`.

### Step 2: Configure `application.properties`
Set a unique, hyphenated `spring.application.name` (avoid underscores `_` as they can cause URI hostname resolution issues):
```properties
spring.application.name=inventory-service
server.port=8080

# Eureka Server location (default is http://localhost:8761/eureka/)
eureka.client.serviceUrl.defaultZone=http://localhost:8761/eureka/
eureka.instance.prefer-ip-address=true
```

### Step 3: Use `@LoadBalanced` for Inter-Service HTTP Clients
* **With `RestClient` / `RestTemplate`:** Annotate the client builder bean with `@LoadBalanced` so Spring resolves service names via Eureka instead of treating `inventory-service` as a DNS hostname:
  ```java
  @Bean
  @LoadBalanced
  public RestClient.Builder restClientBuilder() {
      return RestClient.builder();
  }
  ```
* **With OpenFeign (`@FeignClient(name = "inventory-service")`):** Client-side load balancing via Eureka is automatic—no `@LoadBalanced` annotation is needed.

---

## 6. Testing Multi-Instance Load Balancing & Failover

1. Start `service-registry` (`8761`), `inventory-service` (`8080`), and `order-service` (`9090`).
2. Launch a **second instance** of `inventory-service` on port `8081`:
   ```bash
   java -jar -Dserver.port=8081 inventory-service-0.0.1-SNAPSHOT.jar
   ```
3. Refresh `http://localhost:8761` and confirm `INVENTORY-SERVICE` shows **2 running instances** (`8080` and `8081`).
4. Send multiple `POST /orders` requests from `order-service` and observe requests alternating across both instances.
5. **Failover Test:** Stop the instance on port `8080`. After Eureka evicts the dead instance (or refreshes its registry cache), subsequent calls from `order-service` continue succeeding via port `8081`.
