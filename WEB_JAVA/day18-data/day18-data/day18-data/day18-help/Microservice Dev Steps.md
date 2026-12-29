Development  Steps For MS(microservice) based ECommerce Application 

1. Create Inventory Service  
Standard naming conventions
Project Name - inventory-service
spring.application.name : inventory-service 
port no - 8080
- seperate spring boot app

 - DB - inventory_db
 - Table - inventory
 - Entity - InventoryItem
  DAO,Service n Controller

Walk through the layers.
Look at - CommandLineRunner in the application class

Test it using Swagger

2. Create Order Service  
Standard naming conventions
Project Name - order-service
spring.application.name : order-service 
- seperate spring boot app
port no - 9090

 - DB - order_db
 - Table - orders
 - Entity - Order
  DAO,Service n Controller

Walk through the layers.

Test it using Swagger


3. Starting objective for Inter MS communication
Customer View 
3.1  Customer signs in & places the order  

Internal MS Communication

3.2 Order MS -> calls Inventory MS 
 -> to check the stock.

3.3 Inventory MS returns
-> Inventory Response (DTO) stating the availability 

3.4 If stock available 
 -> Creates Order , with Order status - CONFIRMED

3.5 calls Inventory MS 
 -> to deduct the stock

3.6 If stock un available 
 -> raise custom Exception
 -> send error response to the client indicating failure
 


4. REST client -> Order Service 
REST Server -> Inventory Service
-> MS call -> using RestTemplate class - synchronous communication

4.1 Configure RestRemplate as a spring bean 
 - in application class
4.2 Inject it as dependency
-In Order Service .

4.3 o.s.web.client.RestTemplate 
 - class , abstracts synchronous HTTP communication
Method
-  ResponseEntity<T> getForEntity(String url , Class<T> result , Object ... uriVariables) throws RestClientException
OR
-  T getForObject(String url , Class<T> result , Object ... uriVariables) throws RestClientException
T - type of the Result (Eg- InventoryResponse)

4.4 Test it !

4.5 BUT RestTemplate is deprecated as of Spring Version 7.1
So use it's alternative in the project - RestClient
- Synchronous communication (blocking HTTP request-response)
-A Spring class that abstracts synchronous HTTP communication.
- Introduced in Spring Framework 6.1.
- Recommended for new synchronous HTTP client code.

Steps
4.6 Configure `RestClient` as a Spring Bean

In the Order Service, configure `RestClient` in the application configuration class.

@Configuration
public class AppConfig {

    @Bean
    public RestClient restClient(
            RestClient.Builder builder) {

        return builder
                .baseUrl("http://host:port of Inventory Service")
                .build();
    }
}

 4.7 Inject `RestClient` as a Dependency into the Order Service

4.8 RestClient Methods



1. get()

Initiates an HTTP GET request.


restClient.get()
          .uri("/inventory/{skuCode}", skuCode)
          .retrieve()
          .body(InventoryResponse.class);


2. post()

Initiates an HTTP POST request.


restClient.post()
          .uri("/inventory/check")
          .body(inventoryRequest)
          .retrieve()
          .body(InventoryResponse.class);


3. put()

Initiates an HTTP PUT request.


restClient.put()
          .uri("/inventory/deduct")
          .body(inventoryRequest)
          .retrieve()
          .toBodilessEntity();


4. `retrieve()`**

Executes the HTTP request and provides access to the response.

5. body(Class<T> bodyType)

Converts the response body into the specified Java type.

Here, `T` represents the type of the result, e.g., `InventoryResponse`.

6. toEntity(Class<T> bodyType)

Returns the response as a `ResponseEntity<T>`, containing the response body, HTTP status, and headers.



5. Problem -
 In real world  , MicroServices based distributed architecture 
 - there will be so many services(MS)  & so many of their instances running.
How will they find & communicate(synchronous) with each other ?
 - To Avoid hard coding of hostname  & port numbers of the MS
 - Use  Service Registry & Discovery  Design Pattern
It allows different micro services to locate(discover) & communicate with each other w/o hardcoding any details
 - Uses unique service names
 - client side load balancing.
Refer - "Service Registry & Discovery.txt"
Diagram - "Service Registry.png"


5.1 Enter Spring Cloud Framework
- yet another framework from Spring eco system
- Offers ready made implementation of standard MS(Microservice) design patterns
 - eg Service Registry n Discovery ,Client side  Load Balancing , MS Communication(sync n async) , Centralised Config Server , Tracing , Circuit Breaker.....

6. Use
 - Service Registry & Discovery
 - Steps 
 - Create Spring boot application 
 - Add dependency starter 
  - Spring Cloud Netflix Eureka server
 - configure it as Eureka Server (using application.properties)
   eureka.client.fetch-registry=false 
   eureka.client.register-with-eureka=false   
 
   server.port=8761 (Default port for Eureka Server - can be changed to any free port)
  - Add annotation on Application class (Spring Boot Application)
  @EnableEurekaServer

7. Run Eureka server dashboard
http://localhost:8761
 - display dashboard.
- NO instances registered yet !!!!

8. Register  Inventory & Order Micro services 
 - as Eureka clients
 - so that 
 - host & port will be replaced by service names - in the URL
 - supports client side  load balancing automatically

9. Dev Steps 
 - add Eureka client  dependency 
   in  Business  Microservices
 - add property in application.propeties
eureka.client.service-url.defaultZone=http://localhost:otherPort/eureka/
(optional property - if Eureka server is running on the default port - 8761)
  eureka.instance.prefer-ip-address=true
(tells your microservice to advertise its  IP address to the Eureka Server instead of its computer/host name (like DESKTOP-ABC123 or a random Docker container ID). This avoids UnknownHostException , in Docker containers later.
 - Eureka discovery client supplies in readymade manner (via Spring cloud loadbalancer starter)
  - client side load balancing .

10. To use it
 Must add - @LoadBalanced on RestTemplate Bean
-Required to resolve service names via Eureka Service Service registry

 Problem n solution 
 - Refer to
 What is the role of @LoadBalanced with Eureka.txt"

Problem - I/O error on GET request for inventory-service
Reason - Inter MS communication call failed due to absence of load balancing
Solution
- Add @LoadBalanced 
 - along with RestTemplate


IMPORTANT Naming convention
spring.application.name=inventory-service (Can add - BUT not _)


11.  Test (confirm) load balancing
 - Create multiple instances of inventory-service , running on different port numbers
 - To change the port number 
  - java -jar -Dserver.port=8081 SprinBootApp.jar
 - Make MS calls , to check load balancing
 - Confirm 
  - stop one of the instances n check  if the downstream MS call still works !
Tip - After stopping one instance , run some other end point (Eureka understands & reposnd to it faster!!!!)


12 
  Common Disadvantage of RestTemplate | WebClient | RestClient approach 
  - lot of boilerplate code(Developer has to to use APIs & make the Inter service call)

 Spring Cloud offers a solution , in form of 
 - Open Feign Client
 - Declarative HTTP client 
 - Simplifies the process of making HTTP requests to other MS
 - Define client interfaces with annotations, instead of writing boilerplate code for HTTP communication.

13. Dev Steps to use  Spring Cloud OpenFeign Library
 - Add  OpenFeign dependency , to Client Business MS (eg - OrderMS)
 - Add @EnableFeignClients on the spring boot application class
   - to start auto scanning for Open Feign Client interfaces.

 - Create interface in the Client Service package
  - Annotate it with - @FeignClient (name="ServiceID")
    - ServiceID should match with actual service name (spring.application.name)
  - Declare request handling methods 
    with Spring MVC annotations  (@GetMapping | @PostMapping......)
   - Tip simply copy it from the RestController methods (along with @PathVariable | @RequestParam @RequestBody) - replace return type ResponseEntity<?> by actual response DTO.

/**
 *  FEIGN CLIENT — The Core of Inter-Service Communication  *
 * @FeignClient generates a REST HTTP client at runtime from this interface.
 *
 * @FeignClient(name = "inventory-service" , path="/inventory")
 *   → Feign asks Eureka: "Give me instances of 'inventory-service'"
      -> Eureka server returns list of available instances to the Feign Client
 *   → Load balancer picks one (round-robin by default)
 *   → HTTP request is made to that instance
 *
 * No RestTemplate, no WebClient, no URLs hardcoded anywhere.
 * Just declare the interface — Spring does the rest.
 *
 * The method signatures mirror the @RequestMapping in InventoryController.
 */
@FeignClient(
    name = "inventory-service"          // Must match spring.application.name of target service
    , path="/inventory"
    
)
public interface InventoryClient {

    /**
     * Maps to: GET http://inventory-service/inventory/check?skuCode=X&quantity=Y
     *
     * Feign handles:
     *  - Serializing @RequestParam into the query string
     *  - Making the HTTP GET
     *  - Deserializing the JSON response into InventoryResponse
     */
    @GetMapping("/inventory/check")
    InventoryResponse checkStock(
        @RequestParam("skuCode") String skuCode,
        @RequestParam("quantity") int quantity
    );



13.1 
In Order MS , inject open feign client , in the service layer & call the method 
(Inter service call)
Eg. private final InventoryClient inventoryClient;

14. Test it. 
Test it for load balancing also (stopping one instance . Note - It takes some time for Eureka Service Registry to detect this change. So till then it gives error. So try after some time !)



15. API Gateway 
 - design pattern to centralize  external client calls.
 - Spring Cloud Gateway is a library built on the Spring Framework .
 - Can create API gateways for routing and managing API traffic in microservices architectures.
 -  It offers features like routing, filtering, and load balancing, and integrates well with  other Spring projects or other tehchnology projects.
 - Can add cross cutting concerns like security
 - It's built on Spring WebFlux, enabling a reactive and non-blocking approach to    handling traffic. (Uses Reactive Programming)
 - Uses Netty Server


Dev Steps of API Gateway
1. Create new spring boot project(microservice) , with only below mentioned dependencies
 - (Spring Reactive Web ,Reactive gateway, dev tools,eureka client)
  
 - It will add following dependencies in pom.xml
  spring-boot-starter-webflux
  spring-cloud-starter-netflix-eureka-client
  spring-cloud-gateway-server-webflux
  reactor-test

2. Configure application.properties 
 - server.port (Netty Server)

#register it as Eureka client , with Eureka server Url
eureka.client.serviceUrl.defaultZone=http://localhost:8761/eureka/

#Configure the routes for different microservices (eg -  inventory & order) 
spring.cloud.gateway.server.webflux.routes[0].id=unique-service-id
spring.cloud.gateway.server.webflux.routes[0].uri=lb://Service-Name (i.e spring.application.name of the Inventory MS)
spring.cloud.gateway.server.webflux.routes[0].predicates[0]=Path=/url-pattern/**


3. Test it !
- Start Eureka Server
- Start Api Gateway (check console)
- Start Business  Services
- First try with directl URLs , with swagger

- Then try then on postman | browser (for GET) with API Gateway

