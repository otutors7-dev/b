# Implementing JWT Authentication & Authorization in Spring Boot

A complete, step-by-step developer guide for securing a Spring Boot (3.x / 4.x / Spring Security 6+) REST API using stateless JSON Web Tokens (JWT) and JJWT (`0.13.0`).

---



---

## Step 1: Add Dependencies in `pom.xml`

Add Spring Security and the JJWT (`0.13.0`) libraries (`jjwt-api`, `jjwt-impl`, and `jjwt-jackson`) to your `pom.xml`:

```xml
<!-- Spring Security -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.security</groupId>
    <artifactId>spring-security-test</artifactId>
    <scope>test</scope>
</dependency>

<!-- JJWT (JSON Web Token Support) -->
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.13.0</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.13.0</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.13.0</version>
    <scope>runtime</scope>
</dependency>
```

### 1.1 Configure Properties in `application.properties`

Define the token expiration duration (in milliseconds) and your cryptographic secret key:

```properties
# JWT Configuration
# Example: 86400000 ms = 24 hours
jwt.expiration.time=86400000

# Must be at least 256 bits (32+ characters for UTF-8, or a 256-bit Base64 string)
jwt.secret=your-super-secret-256-bit-key-minimum-32-chars-long
```

### 1.2 Generating a Strong Secret Key

* Generate a cryptographically secure 256-bit (or 512-bit) key using a generator such as `https://jwtsecrets.com/` or via OpenSSL:
  ```bash
  openssl rand -base64 32
  ```
* Never commit production secrets to version control; inject them via environment variables (`${JWT_SECRET}`) in production.

---

## Step 2: Create the Security Configuration Class

Create a `security` package under your base package (e.g., `com.healthcare.security`) and define `SecurityConfig.java`.

### Class-Level Annotations
* `@Configuration` — Marks the class as a Spring Java configuration source.
* `@EnableWebSecurity` — Enables Spring Security's web security support and `SecurityFilterChain` customization.
* `@EnableMethodSecurity` — Enables method-level security annotations such as `@PreAuthorize` and `@Secured`.

### 2.1 Configure `SecurityFilterChain`
Configure the security chain to be completely stateless and define URL-level authorization rules:
* **Disable CSRF:** `.csrf(csrf -> csrf.disable())` — Safe for stateless REST APIs that rely on `Authorization: Bearer` headers rather than session cookies.
* **Stateless Sessions:** `.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))` — Prevents Spring Security from creating or using `HttpSession` (`JSESSIONID`).
* **Public Endpoints (`.permitAll()`):** Sign-in, sign-up, public doctor listings, and Swagger UI endpoints.
* **Role-Based Protected Endpoints:**
  * `.hasRole("PATIENT")` — e.g., booking an appointment.
  * `.hasAnyRole("PATIENT", "DOCTOR")` — e.g., canceling an appointment.
  * `.hasRole("ADMIN")` — e.g., viewing all patients.
  * `.anyRequest().authenticated()` — Requires a valid JWT for all remaining endpoints.

### 2.2 Configure `AuthenticationManager` & `PasswordEncoder` Beans
* **`AuthenticationManager`:** Expose via `AuthenticationConfiguration.getAuthenticationManager()` so `UserController` / `UserService` can authenticate login credentials programmatically.
* **`PasswordEncoder`:** Expose `BCryptPasswordEncoder` so `DaoAuthenticationProvider` can verify raw incoming passwords against hashed database passwords.

```java
package com.healthcare.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 1. Disable CSRF for stateless REST APIs
            .csrf(csrf -> csrf.disable())

            // 2. Do not create or use HttpSession
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // 3. Configure endpoint authorization rules
            .authorizeHttpRequests(auth -> auth
                // Public endpoints
                .requestMatchers(
                    "/users/signin",
                    "/users/signup",
                    "/users/encrypt-passwords",
                    "/v3/api-docs/**",
                    "/swagger-ui/**",
                    "/swagger-ui.html"
                ).permitAll()
                .requestMatchers(HttpMethod.GET, "/doctors/**").permitAll()

                // Role-based protected endpoints
                .requestMatchers(HttpMethod.POST, "/appointments/book").hasRole("PATIENT")
                .requestMatchers(HttpMethod.DELETE, "/appointments/cancel/**").hasAnyRole("PATIENT", "DOCTOR")
                .requestMatchers("/patients/**").hasRole("ADMIN")

                // All other endpoints require authentication
                .anyRequest().authenticated()
            )

            // 4. Register custom JWT filter before UsernamePasswordAuthenticationFilter
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

---

## Step 3: Implement `UserDetailsService` (`CustomUserDetailsServiceImpl`)

Create a service class that bridges your database `User` entity with Spring Security's authentication provider.

* **Annotations:** `@Service` and `@Transactional(readOnly = true)`
* **Dependency:** `UserRepository`
* **Method:** `loadUserByUsername(String email)` fetches the user by email and wraps it in `CustomUserDetailsImpl`, throwing `UsernameNotFoundException` if not found.

```java
package com.healthcare.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.healthcare.entities.User;
import com.healthcare.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CustomUserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        return new CustomUserDetailsImpl(
                user.getId(),
                user.getEmail(),
                user.getPassword(),
                user.getRole().name()
        );
    }
}
```

---

## Step 4: Create `CustomUserDetailsImpl` (Implementing `UserDetails`)

Instead of polluting your JPA `User` entity with Spring Security interfaces, create a dedicated adapter class `CustomUserDetailsImpl` implementing `UserDetails`.

### Fields & Design
* Holds `userId`, `email`, `password` (nullified when reconstructed from JWT claims), `roleName`, and `authorities`.
* `getUsername()` returns `email`.
* `getPassword()` returns `password`.
* `getAuthorities()` returns `List.of(new SimpleGrantedAuthority("ROLE_" + roleName))` so `.hasRole(...)` matches cleanly.

```java
package com.healthcare.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import lombok.Getter;

@Getter
public class CustomUserDetailsImpl implements UserDetails {

    private final Long userId;
    private final String email;
    private final String password;
    private final String roleName;
    private final Collection<? extends GrantedAuthority> authorities;

    public CustomUserDetailsImpl(Long userId, String email, String password, String roleName) {
        this.userId = userId;
        this.email = email;
        this.password = password;
        this.roleName = roleName;
        // Ensure ROLE_ prefix is present for Spring Security's hasRole() checks
        String formattedRole = roleName.startsWith("ROLE_") ? roleName : "ROLE_" + roleName;
        this.authorities = List.of(new SimpleGrantedAuthority(formattedRole));
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }
}
```

---

## Step 5: Create `JwtUtils` Utility Bean

Create `JwtUtils.java` inside the `security` package to handle secret key initialization, JWT creation, and JWT parsing/verification.

### 5.1 Initialize Secret Key (`@PostConstruct`)
* Inject `jwt.expiration.time` and `jwt.secret` via `@Value`.
* In `@PostConstruct`, convert `jwtSecret` into a `javax.crypto.SecretKey` using `Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8))` (or `Decoders.BASE64.decode(jwtSecret)` if using a Base64 string).

### 5.2 Generate Signed JWT
* Use `Jwts.builder()` to set:
  * `.subject(userDetails.getEmail())`
  * `.issuedAt(new Date())`
  * `.expiration(new Date(System.currentTimeMillis() + jwtExpirationTime))`
  * `.claims(Map.of("user_id", userDetails.getUserId(), "role", userDetails.getRoleName()))`
  * `.signWith(secretKey)`
  * `.compact()`

### 5.3 Verify & Parse JWT
* Use `Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(jwt).getPayload()` to validate the signature and expiration and return the `Claims`.
* Throws `ExpiredJwtException`, `UnsupportedJwtException`, `MalformedJwtException`, `SignatureException`, or `IllegalArgumentException` if invalid.

```java
package com.healthcare.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class JwtUtils {

    @Value("${jwt.expiration.time}")
    private long jwtExpirationTime;

    @Value("${jwt.secret}")
    private String jwtSecret;

    private SecretKey secretKey;

    @PostConstruct
    public void init() {
        // Use Decoders.BASE64.decode(jwtSecret) if your secret is Base64-encoded
        this.secretKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        log.info("JWT SecretKey initialized successfully");
    }

    public String generateJwtToken(CustomUserDetailsImpl userDetails) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationTime);

        return Jwts.builder()
                .subject(userDetails.getEmail())
                .issuedAt(now)
                .expiration(expiryDate)
                .claims(Map.of(
                        "user_id", userDetails.getUserId(),
                        "role", userDetails.getRoleName()
                ))
                .signWith(secretKey)
                .compact();
    }

    public Claims validateAndParseClaims(String jwt) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(jwt)
                .getPayload();
    }
}
```

---

## Step 6: Implement the Sign-In Endpoint (`UserController` / `AuthController`)

### 6.1 Endpoint Specification
* **URI:** `POST /users/signin`
* **Request Body (`AuthRequest` DTO):** `email`, `password`
* **Success Response:** `201 Created` (or `200 OK`) with `AuthResponse` DTO (`jwt`, `message`)
* **Failure Response:** `401 Unauthorized` with `ApiResponse` DTO (`status: "Failure"`, `timestamp`, `message`)

### Internal Authentication Flow
1. Wrap the incoming `email` and raw `password` in an unauthenticated `UsernamePasswordAuthenticationToken`.
2. Pass it to `authenticationManager.authenticate(auth)`.
3. Internally, `AuthenticationManager` delegates to `DaoAuthenticationProvider`, which:
   * Calls `CustomUserDetailsServiceImpl.loadUserByUsername(email)` to fetch the user from the DB.
   * Uses `PasswordEncoder.matches(rawPassword, encodedPassword)` to verify the password.
   * Returns a fully authenticated `Authentication` object whose `Principal` is `CustomUserDetailsImpl` (with password erased).
4. Extract `CustomUserDetailsImpl` from `fullyAuth.getPrincipal()`, generate the JWT via `jwtUtils.generateJwtToken(userDetails)`, and return it to the client.

```java
package com.healthcare.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.healthcare.dtos.ApiResponse;
import com.healthcare.dtos.AuthRequest;
import com.healthcare.dtos.AuthResponse;
import com.healthcare.security.CustomUserDetailsImpl;
import com.healthcare.security.JwtUtils;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    @PostMapping("/signin")
    public ResponseEntity<?> signIn(@RequestBody @Valid AuthRequest request) {
        try {
            // 1. Create unauthenticated token with credentials
            Authentication unauthenticatedToken = new UsernamePasswordAuthenticationToken(
                    request.getEmail(),
                    request.getPassword()
            );

            // 2. Authenticate via AuthenticationManager -> DaoAuthenticationProvider
            Authentication fullyAuthenticated = authenticationManager.authenticate(unauthenticatedToken);

            // 3. Extract principal and generate JWT
            CustomUserDetailsImpl userDetails = (CustomUserDetailsImpl) fullyAuthenticated.getPrincipal();
            String jwt = jwtUtils.generateJwtToken(userDetails);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new AuthResponse(jwt, "Authentication successful"));

        } catch (AuthenticationException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse("Failure", "Invalid email or password"));
        }
    }
}
```

---

## Step 7: Test the Sign-In Endpoint in Swagger

1. Start the Spring Boot application and open Swagger UI (`http://localhost:8080/swagger-ui.html`).
2. Execute `POST /users/signin` with a valid user's `email` and `password`.
3. Verify that the response returns HTTP `201 Created` containing the signed JWT string.

---

## Step 8: Client-Side Token Storage & Transmission (React / JS)

* **Storage Options:**
  * **`HttpOnly` Cookie (Recommended for Production):** Set by the server with `HttpOnly`, `Secure` (HTTPS only), and `SameSite=Strict` flags. JavaScript cannot read it, protecting against XSS attacks, while `SameSite=Strict` mitigates CSRF.
  * **`localStorage` / `sessionStorage`:** Simpler for SPA prototypes, though accessible to JavaScript (vulnerable to XSS).
* **Sending the Token:**
  * Configure an Axios/Fetch request interceptor to attach the token to every outgoing API request:
    ```http
    Authorization: Bearer <your-jwt-token>
    ```
  * *(If stored in an `HttpOnly` cookie, the browser attaches the cookie automatically and your server filter reads it from `request.getCookies()` instead of the `Authorization` header.)*

---

## Step 9 & 10: Create & Register the Custom JWT Verification Filter

Spring Security does not include a built-in symmetric-key JWT filter out of the box, so create `JwtAuthenticationFilter` extending `OncePerRequestFilter`.

### How It Works
1. **Skip Public Endpoints (`shouldNotFilter`):** Override `shouldNotFilter(HttpServletRequest)` using `AntPathMatcher` to skip JWT inspection on public paths (e.g., `/users/signin`, `/users/signup`, Swagger docs, `GET /doctors/**`). If a client sends an expired token in storage while trying to sign in, skipping this filter ensures `/users/signin` isn't blocked with a `401`.
2. **Extract Header:** Read the `Authorization` header. If it is missing or does not start with `"Bearer "`, call `filterChain.doFilter(request, response)` and return immediately (leaving the user anonymous for downstream filters to evaluate).
3. **Validate & Parse Claims:** Strip `"Bearer "` and pass the token to `jwtUtils.validateAndParseClaims(jwt)`.
4. **Populate `SecurityContextHolder`:**
   * Extract `email` (`claims.getSubject()`), `userId` (`claims.get("user_id", Long.class)`), and `role` (`claims.get("role", String.class)`).
   * Construct `CustomUserDetailsImpl` (with `password = null`).
   * Create an authenticated `UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities())`.
   * Store it in `SecurityContextHolder.getContext().setAuthentication(authToken)`.
   * Call `filterChain.doFilter(request, response)` to pass control to `ExceptionTranslationFilter` and `AuthorizationFilter`.
5. **Handle Invalid/Expired Tokens (`catch` block):**
   * Call `SecurityContextHolder.clearContext()`.
   * Set HTTP status `401 Unauthorized` (`HttpServletResponse.SC_UNAUTHORIZED`) and `Content-Type: application/json`.
   * Serialize `ApiResponse` to JSON using Jackson (`ObjectMapper` in Boot 3 / `JsonMapper` in Boot 4) and write it to `response.getWriter()`, returning without calling `filterChain.doFilter()`.
6. **Filter Chain Registration (Step 10):** Register in `SecurityConfig` via `.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)` so it runs **before** `ExceptionTranslationFilter` and `AuthorizationFilter`.

```java
package com.healthcare.security;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fasterxml.jackson.databind.ObjectMapper; // Use tools.jackson.databind.json.JsonMapper in Spring Boot 4
import com.healthcare.dtos.ApiResponse;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final ObjectMapper objectMapper;

    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    private static final List<String> PUBLIC_URLS = List.of(
            "/users/signin",
            "/users/signup",
            "/users/encrypt-passwords",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html"
    );

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getServletPath();

        // Skip JWT validation for public GET /doctors/** endpoints
        if (HttpMethod.GET.matches(request.getMethod()) && PATH_MATCHER.match("/doctors/**", path)) {
            return true;
        }

        // Skip JWT validation for all configured public URLs
        return PUBLIC_URLS.stream().anyMatch(pattern -> PATH_MATCHER.match(pattern, path));
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        // 1. If no Bearer token is present, continue chain as anonymous
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String jwt = authHeader.substring(7);

        try {
            // 2. Validate JWT and extract claims
            Claims claims = jwtUtils.validateAndParseClaims(jwt);

            String email = claims.getSubject();
            Long userId = claims.get("user_id", Long.class);
            String role = claims.get("role", String.class);

            // 3. Reconstruct UserDetails and store Authentication in SecurityContext
            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                CustomUserDetailsImpl userDetails = new CustomUserDetailsImpl(userId, email, null, role);

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authToken);
            }

            // 4. Delegate to the next filter in the chain
            filterChain.doFilter(request, response);

        } catch (Exception ex) {
            log.error("JWT validation failed: {}", ex.getMessage());

            // 5. Clear context and write 401 JSON response directly
            SecurityContextHolder.clearContext();
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");

            ApiResponse errorResponse = new ApiResponse("Failed", ex.getMessage());
            response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
        }
    }
}
```

---

## Step 11: End-to-End Testing Sequence

Follow this verification checklist in Swagger UI to validate authentication and role-based authorization:

1. **Reset Database:** Drop and recreate the database `healthcare_monolith_secured`.
2. **Update Configuration:** Set your database password in `application.properties`.
3. **Start Application:** Run the `HealthcareMonolithicJWT` Spring Boot application.
4. **Open Swagger UI:** Navigate to `http://localhost:8080/swagger-ui.html`.
5. **Encrypt Existing Seed Passwords:**
   * Run the `PATCH` endpoint on `user-controller` to encrypt plaintext seed passwords in the `users` table.
   * Verify in the database that all passwords are now BCrypt-hashed (`$2a$...`).
6. **Verify Public Endpoint (`permitAll`):**
   * Call `GET /doctors` on `doctor-controller` without a token.
   * **Expected Result:** `200 OK` with the list of all doctors.
7. **Verify Unauthenticated Access to Protected Endpoint:**
   * Call `GET /patients` on `patient-controller` (restricted to `ROLE_ADMIN`) without a token.
   * **Expected Result:** `401 Unauthorized` (or `403 Forbidden` if an authenticated non-admin token is used).
8. **Test Admin Login & Authorized Access:**
   * Call `POST /users/signin` with admin credentials and copy the returned JWT.
   * Click **Authorize** in Swagger UI and paste the token (`Bearer <token>`).
   * Re-run `GET /patients` on `patient-controller`.
   * **Expected Result:** `200 OK` with the list of patients.
9. **Test Role Mismatch (`403 Forbidden`) & Patient Access:**
   * While still authorized as **Admin**, try calling `POST /appointments/book` (restricted to `ROLE_PATIENT`).
   * **Expected Result:** `403 Forbidden` (Access Denied).
   * Sign in with **Patient** credentials via `POST /users/signin`, update the Swagger **Authorize** token with the patient's JWT, and re-run `POST /appointments/book`.
   * **Expected Result:** `200 OK` / `201 Created` — appointment booked successfully.
