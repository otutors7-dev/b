# Logging in Spring Boot

## 1. Overview & Auto-Configuration

Logging is a standard requirement in every server-side application (Spring MVC or RESTful web services). Because Spring Boot is an opinionated framework, it auto-configures logging out of the box so you do not need to manage boilerplate setup:

* **Implicit Dependency:** Starters like `spring-boot-starter-web` automatically include `spring-boot-starter-logging`.
* **Logging Facade & Engine:**
  * **SLF4J (Simple Logging Facade for Java):** Acts as the abstraction layer (facade) that your application code interacts with, decoupling your code from the underlying logging implementation. (Spring Boot also bridges Jakarta Commons Logging / JCL to SLF4J).
  * **Logback:** The default underlying logging implementation used by Spring Boot.

---

## 2. Logging Levels (Ascending Order of Severity)

SLF4J and Logback support five standard logging levels, ordered from lowest to highest severity:

| Severity Order | Level | Purpose | Displayed by Default? |
| :--- | :--- | :--- | :--- |
| **1 (Lowest)** | `TRACE` | Very fine-grained diagnostic details (e.g., step-by-step execution flow). | No |
| **2** | `DEBUG` | Detailed diagnostic information useful during development and troubleshooting. | No |
| **3** | `INFO` | General operational messages highlighting application progress (Default level). | **Yes** |
| **4** | `WARN` | Potentially harmful situations or unexpected events that do not stop execution. | **Yes** |
| **5 (Highest)** | `ERROR` | Serious runtime errors or failures that prevent normal operation. | **Yes** |

* **Default Root Level:** `INFO`
* **Behavior:** Setting a log level enables that level **and all levels above it**. By default (`INFO`), Spring Boot displays `INFO`, `WARN`, and `ERROR` logs while suppressing `TRACE` and `DEBUG`.

---

## 3. Adding Logging to Classes

You can add an SLF4J logger to any Spring bean (`@RestController`, `@Service`, `@Repository`, `@Component`) in two ways:

### Option A: Using Lombok (`@Slf4j`) — Recommended
Annotate the class with `@Slf4j`. Lombok automatically generates a `private static final org.slf4j.Logger log` field at compile time.

```java
package com.jobportal.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.extern.slf4j.Slf4j;

@RestController
@Slf4j
public class LoggingController {

    @GetMapping("/")
    public String index() {
        // Logging levels in ascending order of severity
        log.trace("A TRACE Message");
        log.debug("A DEBUG Message");
        log.info("An INFO Message");
        log.warn("A WARN Message");
        log.error("An ERROR Message");

        return "Testing logging here....";
    }
}
```

### Option B: Manual SLF4J `LoggerFactory`
If Lombok is not available, declare the `Logger` instance manually:

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LoggingController {

    private static final Logger log = LoggerFactory.getLogger(LoggingController.class);

    // Use log.info(...), log.debug(...), etc.
}
```

> **Best Practice:** Use parameterized placeholders (`{}`) instead of string concatenation (`+`) so message formatting only occurs if the log level is enabled:
> ```java
> log.info("Fetching user with id: {}", userId);
> ```

---

## 4. Configuring Logging in `application.properties`

### A. Root Logging Level
Control the global default log level across the entire application:

```properties
# Default setting in Spring Boot
logging.level.root=info

# Production / post-testing setting (suppresses TRACE, DEBUG, and INFO)
logging.level.root=error
```

### B. Package- or Module-Specific Logging Levels
Override the root level for specific frameworks or application packages during debugging:

```properties
# Trace Spring Security filter chain and authentication flow
logging.level.org.springframework.security=trace

# Enable debug logs for your application's service layer
logging.level.com.jobportal.service=debug
```

### C. Writing Logs to a File
By default, Spring Boot logs only to the console. To write logs to a file, configure `logging.file.name`:

```properties
# Creates the log file in the Spring Boot project's root directory
logging.file.name=app.log

# Or specify a custom directory path
# logging.file.name=logs/jobportal.log
```

---

## 5. Advanced Customization with `logback-spring.xml`

For advanced formatting, rolling file policies (splitting logs by date or file size), or profile-specific logging rules, add a `logback-spring.xml` (or `logback.xml`) file inside the `src/main/resources/` directory. Spring Boot automatically detects and loads it at startup.
