# Aspect-Oriented Programming (AOP) in Spring

## 1. Why Use AOP?

**Aspect-Oriented Programming (AOP)** separates **cross-cutting concerns** (repetitive, system-wide tasks) from **core business logic** (non-repetitive domain tasks). While Object-Oriented Programming (OOP) uses the **class** as its primary unit of modularity, AOP uses the **aspect**. AOP does not replace OOP; it complements it by achieving horizontal separation across application layers.

### Analogy: Separation of Responsibilities
Imagine your manager asks you to write a stock-trading application *and* manually record every action you take along with how long it took. 
* **Without AOP:** Your core code is cluttered with logging and timing statements.
* **With AOP:** An external observer silently watches, logs, and times your work—as well as your teammates' work—without you needing to write a single line of tracking code inside your business logic.

### Common Cross-Cutting Concerns
* **Logging & Auditing**
* **Performance Monitoring**
* **Transaction Management**
* **Security** (authentication, authorization, attack protection)
* **Exception Handling**

### Built-in (Spring-Supplied) Aspects
Spring already provides ready-made aspects for common enterprise requirements:
1. **Exception Handling:** Separating repetitive exception-handling code (`@RestControllerAdvice` beans) from request-handling logic (`@RestController`).
2. **Transaction Management:** Separating transaction boilerplate (`begin`, `commit`, `rollback`, session closing) from Service-layer business logic via Spring's Transaction Manager bean.
3. **Security:** Decoupling authentication and authorization checks from RESTful web service components.

### Conceptual Equivalents in Other Frameworks
| Technology / Framework | Equivalent Mechanism |
| :--- | :--- |
| **Spring AOP** | Dynamic Proxies (CGLIB / JDK) |
| **Servlet API** | Servlet Filters |
| **Struts 2** | Interceptors |
| **EJB** | `EJBObject` |
| **Hibernate** | Lazy-loading Proxies |
| **RMI** | Stubs |
| **Node.js (Express)** | Middleware |

---

## 2. How Spring AOP Works Under the Hood

Spring Container (SC) implements AOP using the **Interceptor Design Pattern** and **Runtime Weaving**:

1. **Dynamic Proxy Generation:** When an aspect applies to a target bean (such as a Service or Controller), Spring dynamically creates a wrapper **Proxy** object around the target bean using **CGLIB** (Code Generation Library, a third-party bytecode generation library) or JDK dynamic proxies.
2. **Method Interception:** When a caller invokes a method on the bean, the call actually hits the proxy first. The proxy intercepts the execution and runs the aspect's logic **before**, **after**, or **around** the target's core method.
3. **Runtime Weaving:** Weaving is the process of linking aspects with target objects to create an advised object. While frameworks like AspectJ support compile-time or load-time weaving, Spring AOP performs weaving dynamically at **runtime** (method execution time) and supports **method-execution join points** only.

---

## 3. Core AOP Terminology

| Term | Definition |
| :--- | :--- |
| **Concern** | A specific task or responsibility in an application. |
| **Cross-Cutting Concern** | A repetitive task that spans multiple classes or layers (e.g., logging, security, transactions). |
| **Advice** | The action taken by an aspect at a particular join point. Defines **WHAT** to do and **WHEN** to do it. |
| **Join Point** | A specific point during program execution **WHERE** an advice can be applied. In Spring AOP, a join point *always* represents a method execution. |
| **Pointcut** | A predicate/expression that matches a collection of join points, determining *which* methods should be intercepted. |
| **Advisor** | A single unit combining an **Advice** and a **Pointcut**. |
| **Aspect** | A modular class encapsulating cross-cutting concerns (contains pointcuts and advices). Annotated with `@Aspect` and `@Component`. |
| **Target Object** | The application object containing core business logic (e.g., Controller, Service, DAO) being advised by one or more aspects. |
| **Proxy** | The wrapper object created by the Spring Container (via CGLIB) that combines the target object with the applied advices. |
| **Weaving** | Wrapping proxies containing cross-cutting logic around target objects (performed at runtime in Spring AOP). |

---

## 4. Types of Advice

Advice annotations are placed on methods inside an `@Aspect` class to specify **when** the cross-cutting logic runs relative to the target method:

| Annotation | Execution Timing | Use Case |
| :--- | :--- | :--- |
| **`@Before`** | Runs **before** the target method executes. | Request logging, input validation, security checks. |
| **`@AfterReturning`** | Runs **after** the target method completes **successfully** (returns normally). | Auditing return values, post-processing results. |
| **`@AfterThrowing`** | Runs **after** the target method exits by throwing an **exception**. | Error logging, alerting, exception metrics. |
| **`@After`** | Runs **always** after the target method finishes (whether it succeeds or throws an exception—like a `finally` block). | Resource cleanup, final status logging. |
| **`@Around`** | Runs **both before and after** the target method. Most powerful advice; controls whether the target method executes at all via `ProceedingJoinPoint.proceed()`. | Performance timing, caching, custom transaction or retry wrappers. |

---

## 5. JoinPoint & ProceedingJoinPoint

### `org.aspectj.lang.JoinPoint`
You can inject `JoinPoint` as the first parameter in `@Before`, `@After`, `@AfterReturning`, and `@AfterThrowing` advice methods to inspect the intercepted method call:

* `Object[] getArgs()` — Returns the arguments passed to the target method.
* `Signature getSignature()` — Returns metadata/description of the intercepted method (e.g., `joinPoint.getSignature().getName()`).
* `Object getTarget()` — Returns the actual target object being advised.
* `Object getThis()` — Returns the Spring-generated proxy object.
* `String toString()` — Returns a string representation of the advised join point.

### `org.aspectj.lang.ProceedingJoinPoint`
* Sub-interface of `JoinPoint`, used **exclusively** with `@Around` advice.
* Provides `Object proceed() throws Throwable`.
* The Spring Container will only proceed to execute the target business method if your `@Around` advice explicitly invokes `proceedingJoinPoint.proceed()`.

---

## 6. Pointcut Expressions

A pointcut expression tells Spring *which* methods to intercept. You can define it inline inside an advice annotation or declare it once on an empty dummy method using `@Pointcut` for reuse.

### Anatomy of an `execution` Expression
```java
@Before("execution(* com.cdac.service.UserService.*(String, String))")
```
* **`execution(...)`**: Matches method execution join points.
* **`*` (first)**: Matches **any return type**.
* **`com.cdac.service.UserService`**: Matches the target package and class/interface.
* **`*` (second)**: Matches **any method name** inside `UserService`.
* **`(String, String)`**: Matches methods accepting **exactly two `String` parameters**.

### Common Pointcut Designators & Examples
1. **Match all methods in a package (any return type, any arguments):**
   ```java
   @Pointcut("execution(* com.blogs.service.*.*(..))")
   public void allServiceMethods() {}
   ```
   *(Note: `..` inside parentheses matches zero or more arguments of any type.)*

2. **Match methods starting with `add` in any class within a package:**
   ```java
   @Pointcut("execution(* com.app.service.*.add*(..))")
   public void addMethods() {}
   ```

3. **Match specific return type and single parameter type:**
   ```java
   @Pointcut("execution(Vendor com.app.bank.*.*(double))")
   public void bankVendorMethods() {}
   ```

4. **Match setter methods across a package and sub-packages (`..` in package path):**
   ```java
   @Before("execution(public void com.app.model..set*(*))")
   public void loggingAdvice(JoinPoint joinPoint) { /* ... */ }
   ```

5. **Using `within(...)` to match all methods within classes of a package:**
   ```java
   @Pointcut("within(com.app.service.*)")
   public void allMethodsInServicePkg() {}

   @Before("allMethodsInServicePkg()")
   public void allServiceMethodsAdvice() { /* ... */ }
   ```

6. **Using `args(...)` to bind method arguments directly:**
   ```java
   // Applies to bean methods accepting a single String argument
   @Before("args(name)")
   public void logStringArguments(String name) { /* ... */ }
   ```

---

## 7. Implementation Steps

### A. Spring Boot Setup (Annotation-Based)
1. **Add Dependency:** Include `spring-boot-starter-aop` in `pom.xml` (note: `spring-boot-starter-web` includes core AOP classes, though adding `spring-boot-starter-aop` ensures full AspectJ pointcut expression support).
2. **Create Target Beans:** Annotate your business classes with standard stereotypes (`@RestController`, `@Service`, `@Repository`).
3. **Create an Aspect Class:** Annotate a class with both `@Aspect` (marks it as an advisor) and `@Component` (registers it as a Spring bean).
4. **Define Pointcuts & Advices:** Write reusable `@Pointcut` methods and attach `@Before`, `@AfterReturning`, `@AfterThrowing`, `@After`, or `@Around` advices.

### B. Legacy XML-Based Spring Setup
1. Create a standard Java/Maven project and add Spring AOP & AspectJ runtime JARs to the classpath.
2. Add the `aop` XML namespace to your Spring configuration file.
3. Enable `@AspectJ` auto-proxying by adding `<aop:aspectj-autoproxy />` in the XML config.
4. Annotate your business beans (`@Service`, etc.) and aspect class (`@Aspect` + `@Component`), then run the application.

---

## 8. Complete Example: Controller Logging Aspect

**Requirement:** Log every incoming request before it reaches any `@RestController`, log the returned response on success, and log errors if an exception occurs.

```java
package com.jobportal.aspect;

import java.util.Arrays;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;

@Aspect
@Component
@Slf4j
public class ControllerLoggingAspect {

    // 1. Define a reusable pointcut expression on an empty dummy method
    @Pointcut("execution(* com.jobportal.controller.*.*(..))")
    public void controllerMethods() {}

    // 2. Runs BEFORE the controller method executes
    @Before("controllerMethods()")
    public void logBefore(JoinPoint joinPoint) {
        log.info("#### Before {} -> args: {}",
                joinPoint.getSignature().getName(),
                Arrays.toString(joinPoint.getArgs()));
    }

    // 3. Runs AFTER the controller method returns successfully
    @AfterReturning(pointcut = "controllerMethods()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        log.info("#### Returned from {} -> {}",
                joinPoint.getSignature().getName(),
                result);
    }

    // 4. Runs AFTER the controller method throws an exception
    @AfterThrowing(pointcut = "controllerMethods()", throwing = "ex")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable ex) {
        log.error("#### Exception in {} -> {}",
                joinPoint.getSignature().getName(),
                ex.getMessage());
    }

    // 5. Optional: @Around example to measure execution time
    @Around("controllerMethods()")
    public Object measureExecutionTime(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = pjp.proceed(); // Must call proceed() to invoke the target method
        long elapsed = System.currentTimeMillis() - start;
        log.info("#### {} executed in {} ms", pjp.getSignature().getName(), elapsed);
        return result;
    }
}
```
