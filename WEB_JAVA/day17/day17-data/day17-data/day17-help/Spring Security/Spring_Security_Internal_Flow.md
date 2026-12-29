# Spring Security: Internal Flow, Basic Authentication & JWT

> **Scope:** Spring Boot 4.x / Spring Security 7.x, Servlet-based
> applications, REST APIs, and the Job Portal / Healthcare-style
> examples.
>
> 

------------------------------------------------------------------------

## 1. What happens after adding Spring Security?

Spring Security integrates with the Servlet container through a Servlet
filter named `DelegatingFilterProxy`.

### 1.1 Request delegation

``` text
Client Request
      |
      v
Servlet Container
      |
      v
DelegatingFilterProxy
      |  (bridge between Servlet container and Spring-managed beans)
      v
FilterChainProxy
      |
      v
Selects the matching SecurityFilterChain
      |
      v
Executes the filters in that security chain
      |
      v
Application / DispatcherServlet
```

-   **`DelegatingFilterProxy`** is registered with the Servlet
    container. It delegates to a Spring-managed filter bean.
-   **`FilterChainProxy`** is Spring Security's central filter. It
    selects the first matching `SecurityFilterChain`.
-   A `SecurityFilterChain` contains the security filters configured for
    matching requests.
-   Different request patterns can be secured using different
    `SecurityFilterChain` beans.

------------------------------------------------------------------------

## 2. Authentication mechanisms

Authentication answers:

> **Who are you?**

Spring Security supports several authentication mechanisms. The
mechanism used depends on the application's configuration.

### 2.1 Form-based login

For a traditional Spring MVC web application that renders login pages,
form login is commonly configured using:

``` java
http.formLogin(Customizer.withDefaults());
```

The main filter is:

-   `UsernamePasswordAuthenticationFilter`

It processes a form-login request, obtains the username and password,
and delegates authentication to the `AuthenticationManager`.

### 2.2 HTTP Basic authentication

For a REST API, HTTP Basic can be enabled explicitly:

``` java
http.httpBasic(Customizer.withDefaults());
```

The main filter is:

-   `BasicAuthenticationFilter`

> A REST API does not have to use Basic authentication. It can instead
> use bearer-token authentication, OAuth 2.0 etc.

### 2.3 HTTP Basic request flow

1.  A client requests a protected endpoint without credentials.

2.  The server responds with `401 Unauthorized` and normally includes a
    challenge header such as:

    ``` http
    WWW-Authenticate: Basic realm="Realm"
    ```

3.  The client retries with an `Authorization` header:

    ``` http
    Authorization: Basic <Base64(username:password)>
    ```

4.  `BasicAuthenticationFilter` decodes the Base64 value and obtains the
    username and password.

5.  It creates an unauthenticated `UsernamePasswordAuthenticationToken`.

6.  It delegates authentication to the `AuthenticationManager`.

**Important:** Base64 is encoding, not encryption. Basic authentication
must be protected by HTTPS because the credentials can be recovered from
the header.

------------------------------------------------------------------------

## 3. The authentication architecture

The central interfaces and their usual implementations are:

  ------------------------------------------------------------------------------------------
  Interface / component      Typical implementation                  Responsibility
  -------------------------- --------------------------------------- -----------------------
  `Authentication`           `UsernamePasswordAuthenticationToken`   Holds the
                                                                     authentication request
                                                                     or authenticated
                                                                     identity

  `AuthenticationManager`    `ProviderManager`                       Coordinates
                                                                     authentication
                                                                     providers

  `AuthenticationProvider`   `DaoAuthenticationProvider`             Performs a particular
                                                                     type of authentication

  `UserDetailsService`       Custom implementation,                  Loads user data
                             `InMemoryUserDetailsManager`, etc.      

  `UserDetails`              Custom implementation                   Supplies user identity,
                                                                     password and
                                                                     authorities

  `PasswordEncoder`          `BCryptPasswordEncoder`                 Verifies passwords and
                                                                     encodes new passwords
  ------------------------------------------------------------------------------------------

### 3.1 Authentication token

For username/password authentication:

``` java
Authentication authentication =
    new UsernamePasswordAuthenticationToken(username, password);
```

This creates an **unauthenticated** token containing the submitted
credentials.

The token is passed to:

``` java
AuthenticationManager.authenticate(authentication);
```

On successful authentication, the returned `Authentication` represents
the authenticated user. It normally contains:

-   `principal`: the authenticated identity, often a `UserDetails`
    object.
-   `credentials`: usually cleared (`null`) after successful
    authentication.
-   `authorities`: the user's granted authorities.
-   `authenticated`: `true`.

### 3.2 AuthenticationManager and ProviderManager

`AuthenticationManager` is an interface. Its commonly used
implementation is `ProviderManager`.

`ProviderManager` delegates to its configured list of
`AuthenticationProvider` instances.

Conceptually:

``` text
AuthenticationManager.authenticate(authentication)
                  |
                  v
             ProviderManager
                  |
                  v
       Checks configured providers
                  |
          supports(authentication type)?
                  |
                  v
       AuthenticationProvider.authenticate(...)
```



### 3.3 DaoAuthenticationProvider

For database-backed username/password authentication, Spring Security
commonly uses `DaoAuthenticationProvider`.

It works with:

-   `UserDetailsService`
-   `PasswordEncoder`

Its basic process is:

1.  Call `UserDetailsService.loadUserByUsername(username)`.
2.  Obtain the user's stored details.
3.  Verify the submitted password against the stored encoded password
    using `PasswordEncoder.matches(...)`.
4.  Return an authenticated `Authentication` object if verification
    succeeds.

### 3.4 UserDetailsService

`UserDetailsService` is a functional interface with one method:

``` java
UserDetails loadUserByUsername(String username)
        throws UsernameNotFoundException;
```

The parameter is named `username`, but an application can use an email
address as the username.

Common implementations:

-   **`InMemoryUserDetailsManager`** --- stores user details in memory;
    useful for demos and tests.
-   **`JdbcUserDetailsManager`** --- loads and manages users using JDBC
    and its expected schema.
-   **Custom `UserDetailsService`** --- commonly used with JPA
    repositories in real applications.

Spring Security does not provide a general-purpose JPA
`UserDetailsService` implementation. A JPA application typically
supplies its own.

Example:

``` java
@Service
@RequiredArgsConstructor
public class CustomUserDetailsServiceImpl
        implements UserDetailsService {

    private final UserRepository userRepository;

    

    @Override
    public UserDetails loadUserByUsername(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() ->
                new UsernameNotFoundException("User not found"));

        return new CustomUserDetailsImpl(user);
    }
}
```

### 3.5 UserDetails

`UserDetails` represents the user's security-related information.

Important methods include:

``` java
String getUsername();
String getPassword();
Collection<? extends GrantedAuthority> getAuthorities();
```

It also exposes account-state methods such as `isAccountNonExpired()`,
`isAccountNonLocked()`, `isCredentialsNonExpired()` and `isEnabled()`.

A clean design is to keep the JPA entity separate from Spring Security's
`UserDetails` model:

``` java
public class CustomUserDetailsImpl implements UserDetails {
    // Hold the required user information.

    @Override
    public String getUsername() {
        return user.getEmail();
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(
            new SimpleGrantedAuthority(user.getUserRole().name())
        );
    }
}
```

This assumes that it returns an authority string
such as `ROLE_CANDIDATE`.

### 3.6 GrantedAuthority, roles and permissions

`GrantedAuthority` represents an authority granted to an authenticated
user. `SimpleGrantedAuthority` is a standard implementation.

For example:

``` java
new SimpleGrantedAuthority("ROLE_CANDIDATE")
```

Be precise about the role prefix:

-   `hasAuthority("ROLE_CANDIDATE")` checks the exact authority string.
-   `hasRole("CANDIDATE")` conventionally checks for `ROLE_CANDIDATE`;
    Spring adds the configured role prefix.
-   Do not pass `ROLE_CANDIDATE` to `hasRole(...)` when the default
    `ROLE_` prefix is in use.

------------------------------------------------------------------------

## 4. Password verification and authentication exceptions

### 4.1 BCryptPasswordEncoder

`BCryptPasswordEncoder` implements `PasswordEncoder`.

-   It uses the BCrypt password-hashing function.
-   It generates a random salt when encoding a password.
-   The salt and algorithm parameters are stored as part of the encoded
    password representation.
-   `matches(rawPassword, encodedPassword)` checks a submitted password
    against the stored hash. The application should not decode or
    decrypt the stored password.

Example:

``` java
String encodedPassword = passwordEncoder.encode(rawPassword);

// Later, during authentication:
boolean matches =
    passwordEncoder.matches(rawPassword, encodedPassword);
```

### 4.2 What happens when authentication fails?

Examples include:

-   `UsernameNotFoundException` --- the user lookup did not find a user.
-   `BadCredentialsException` --- the submitted credentials are invalid.

A conceptual flow is:

``` text
UserDetailsService / PasswordEncoder
              |
              v
       DaoAuthenticationProvider
              |
              v
        ProviderManager
              |
              v
       Calling authentication filter
```

The precise exception handling depends on where authentication was
initiated.

  -------------------------------------------------------------------------------
  Where authentication is initiated /         Typical handler
  exception occurs                            
  ------------------------------------------- -----------------------------------
  `UsernamePasswordAuthenticationFilter`      Its `AuthenticationFailureHandler`
  login processing                            

  `BasicAuthenticationFilter` processing a    Its authentication failure
  Basic header                                handling, typically through an
                                              `AuthenticationEntryPoint`

  Custom login controller calling             The exception can propagate to
  `AuthenticationManager.authenticate(...)`   `@RestControllerAdvice`, if not
                                              caught

  
  -------------------------------------------------------------------------------

**Important detail about `UsernameNotFoundException`:**
`DaoAuthenticationProvider` normally hides user-not-found details by
converting the exception to `BadCredentialsException`
(`hideUserNotFoundExceptions` is enabled by default). This helps avoid
revealing whether a username exists.

### 4.3 Authentication success

On successful username/password authentication, the provider returns an
authenticated token, commonly a `UsernamePasswordAuthenticationToken`.

Conceptually:

``` text
UsernamePasswordAuthenticationToken
    principal    = CustomUserDetailsImpl
    credentials  = null
    authorities  = [ROLE_ADMIN]
    authenticated = true
```

The authentication mechanism establishes the authenticated identity. In
a normal security filter flow, the resulting `Authentication` is placed
in the `SecurityContext`, which is held through `SecurityContextHolder`.

For stateless APIs, configure the security context and session policy
appropriately. Do not assume that every authentication mechanism
automatically persists authentication across requests.

------------------------------------------------------------------------

## 5. Authentication, authorization and exception translation filters

These are separate responsibilities.

-   **Authentication filters** establish the caller's identity.
-   **`AuthorizationFilter`** checks whether the caller may access the
    requested resource.
-   **`ExceptionTranslationFilter`** translates certain downstream
    security exceptions into HTTP responses.

### 5.1 Simplified relevant filter order

The exact chain contains additional filters and varies with
configuration. A simplified view for a typical Spring Security
 setup is:

``` text
SecurityContextHolderFilter
          |
          v
Authentication filters
(e.g. BasicAuthenticationFilter,
 UsernamePasswordAuthenticationFilter,
 BearerTokenAuthenticationFilter,
 or a custom JWT filter)
          |
          v
ExceptionTranslationFilter
          |
          v
AuthorizationFilter
          |
          v
DispatcherServlet
          |
          v
Controller
```

The relative order of individual authentication filters depends on which
mechanisms are enabled. The diagram is a conceptual view, not a complete
filter list.

### 5.2 AuthorizationFilter and AuthorizationManager

Example configuration:

``` java
http.authorizeHttpRequests(auth -> auth
    .requestMatchers("/admin/**").hasRole("ADMIN")
    .requestMatchers("/candidate/**").hasRole("CANDIDATE")
    .requestMatchers("/public/**").permitAll()
    .anyRequest().authenticated()
);
```

`AuthorizationFilter` delegates the access decision to an
`AuthorizationManager`.

The decision uses the current `Authentication` and the configured
authorization rules.

For example, applying for a job might require:

``` java
.requestMatchers(HttpMethod.POST, "/job-applications")
    .hasRole("CANDIDATE")
```

### 5.3 ExceptionTranslationFilter

`ExceptionTranslationFilter` does not authenticate users and does not
decide which roles are allowed. It bridges downstream security
exceptions to HTTP behavior.

Its important cases are:

  -----------------------------------------------------------------------
  Exception                           Typical handling
  ----------------------------------- -----------------------------------
  `AuthenticationException`           Invoke `AuthenticationEntryPoint`

  `AccessDeniedException` for an      Commence authentication using
  anonymous user                      `AuthenticationEntryPoint`

                   
  -----------------------------------------------------------------------

A key point: authentication filters such as `BasicAuthenticationFilter`
and `UsernamePasswordAuthenticationFilter` normally appear **before**
`ExceptionTranslationFilter`. Therefore, exceptions raised while those
filters process credentials are normally handled by those authentication
filters, not by `ExceptionTranslationFilter`.

### 5.4 401 versus 403

**Scenario A: The caller is not authenticated**

A request to `/admin/dashboard` requires authentication, but the caller
is anonymous.

-   Authorization denies access.
-   `ExceptionTranslationFilter` recognizes that authentication is
    required.
-   It invokes the configured `AuthenticationEntryPoint`.
-   A REST API commonly returns **401 Unauthorized**.

**Scenario B: The caller is authenticated but lacks the required role**

A `ROLE_CANDIDATE` user requests `/admin/dashboard`.

-   Authentication has succeeded.
-   `AuthorizationFilter` checks the ADMIN requirement.
-   It throws `AccessDeniedException`.
-   `ExceptionTranslationFilter` invokes the `AccessDeniedHandler`.
-   The response is **403 Forbidden**.

  -----------------------------------------------------------------------
  Status                              Meaning
  ----------------------------------- -----------------------------------
  **401 Unauthorized**                The request lacks acceptable
                                      authentication; the caller must
                                      authenticate.

  **403 Forbidden**                   The caller is authenticated but is
                                      not allowed to access the resource.
  -----------------------------------------------------------------------

> Status codes can be customized. For example, an application may return
> a 401 for invalid credentials and a 403 for an authenticated user who
> lacks authority.

### 5.5 Who handles BadCredentialsException?


**Case 1 --- Standard Basic or form login**

The authentication filter that processes the credentials handles the
failure:

-   Form login: `AuthenticationFailureHandler`.
-   HTTP Basic: authentication failure handling, typically using an
    `AuthenticationEntryPoint`.

**Case 2 --- Custom REST login controller**

For example:

``` java
@PostMapping("/signin")
public ResponseEntity<?> signIn(@RequestBody AuthRequest request) {
    Authentication authentication =
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.getEmail(),
                request.getPassword()
            )
        );

    // Generate token and return response.
    return ResponseEntity.ok().build();
}
```

If `authenticate(...)` throws `BadCredentialsException`, it propagates
from the controller unless caught. A `@RestControllerAdvice` can handle
it:

``` java
@ExceptionHandler(AuthenticationException.class)
public ResponseEntity<ApiResponse> handleAuthenticationException(
        AuthenticationException ex) {

    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .body(new ApiResponse("Failed", "Invalid email or password"));
}
```

`ExceptionTranslationFilter` does not normally handle this controller
exception: the controller executes after the security filter chain has
allowed the request to reach the `DispatcherServlet`.

------------------------------------------------------------------------

## 6. What is JWT?

JWT stands for **JSON Web Token**.

It is a compact, URL-safe token format commonly used to represent claims
between parties. A signed JWT can be used to carry identity and
authorization-related claims.

JWT is often used with stateless REST APIs, but JWT itself does not
automatically make an application stateless or secure.

### 6.1 JWT structure

A compact JWT has three Base64URL-encoded parts separated by dots:

``` text
Header.Payload.Signature
```

#### 1. Header

Contains metadata such as the token type and signing algorithm:

``` json
{
  "alg": "HS256",
  "typ": "JWT"
}
```

#### 2. Payload

Contains claims such as subject, user ID, role, issued-at time and
expiry time:

``` json
{
  "sub": "candidate@example.com",
  "user_id": 1,
  "user_role": "ROLE_CANDIDATE"
}
```

#### 3. Signature

For an HMAC-SHA-256 signed JWT, the signature is based on the encoded
header and payload plus the secret key:

``` text
HMACSHA256(
    Base64URL(Header) + "." + Base64URL(Payload),
    SecretKey
)
```

The resulting signature is Base64URL-encoded.

**Security points:**

-   Base64URL encoding is not encryption. Anyone holding the token can
    generally decode and read its header and payload.
-   A signature provides integrity and authenticity; it does not provide
    confidentiality.
-   Do not put passwords, secrets or sensitive personal data in ordinary
    JWT claims.
-   Use HTTPS.
-   Validate the signature and relevant claims, including expiration and
    issuer/audience where applicable.
-   Keep signing keys secret and sufficiently strong. Prefer a managed
    secret store or secure configuration rather than committing secrets
    to source control.

------------------------------------------------------------------------

## 7. Why use JWT instead of Basic authentication?

With HTTP Basic, the client sends the username and password with each
authenticated request. HTTPS protects the transport, but the application
still repeatedly presents the user's long-lived credentials.

With a bearer-token design:

``` text
Basic authentication
--------------------
Every request
     |
     v
Username + password
     |
     v
Credential verification
```

``` text
JWT bearer authentication
-------------------------
Login request
     |
     v
Verify username + password
     |
     v
Issue signed JWT
     |
     v
Client sends token with later requests
     |
     v
Server validates token and reads claims
```

A JWT-based API can validate a signed token locally without querying the
user database on every request, provided the design relies on token
claims and does not require per-request user-state checks.

**Trade-offs **

-   A JWT is not automatically revocable. Revocation, logout, account
    disablement and role changes require an explicit strategy.
-   A long-lived token increases the impact if it is stolen. Use
    sensible expiry times and consider refresh-token rotation.
-   JWT validation still costs CPU and should be implemented carefully.
-   In microservices, services need a consistent trust and
    key-management strategy.
-   OAuth 2.0 / OpenID Connect may be more suitable when using an
    authorization server, delegated access, or third-party clients.

------------------------------------------------------------------------

# Part II --- Implementing JWT in a Spring Boot REST API


## 8. Add dependencies

Add Spring Security and JJWT dependencies. Keep all JJWT modules on the
same version.

Example Maven dependencies (JJWT 0.13.0):

``` xml
<!-- Spring Security -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>

<!-- Optional: security test support -->
<dependency>
    <groupId>org.springframework.security</groupId>
    <artifactId>spring-security-test</artifactId>
    <scope>test</scope>
</dependency>

<!-- JJWT -->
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

## 9. Configure Spring Security

Create a security configuration class in the application's base package.

Common annotations:

``` java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfiguration {
    // Beans and filter-chain configuration
}
```

Configure a `SecurityFilterChain` bean.

Typical REST API choices include:

-   Disable CSRF **only when the authentication design makes that
    appropriate**. A stateless API using an `Authorization: Bearer`
    header is a common case. If authentication is carried automatically
    in cookies, CSRF protection must be considered carefully.
-   Use `SessionCreationPolicy.STATELESS` when the API is genuinely
    stateless.
-   Permit public endpoints such as sign-in, sign-up and selected
    documentation endpoints.
-   Require authentication for protected endpoints.
-   Apply role-based authorization where needed.

For example:

``` java
@Bean
SecurityFilterChain securityFilterChain(
        HttpSecurity http) throws Exception {

    return http
        .csrf(csrf -> csrf.disable())
        .sessionManagement(session -> session
            .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/users/signin", "/users/signup").permitAll()
            .requestMatchers("/admin/**").hasRole("ADMIN")
            .requestMatchers("/candidate/**").hasRole("CANDIDATE")
            .anyRequest().authenticated())
        .addFilterBefore(
            jwtFilter,
            UsernamePasswordAuthenticationFilter.class)
        .build();
}
```



### 9.1 AuthenticationManager bean

A custom login controller can use the configured
`AuthenticationManager`.

One common way to expose it is:

``` java
@Bean
AuthenticationManager authenticationManager(
        AuthenticationConfiguration configuration) throws Exception {
    return configuration.getAuthenticationManager();
}
```

### 9.2 PasswordEncoder bean

``` java
@Bean
PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
```

Use the encoder both when registering a user and when authenticating:

-   Registration: encode the raw password before saving it.
-   Login: `DaoAuthenticationProvider` uses `matches(...)` to compare
    the submitted password with the stored encoded password.

------------------------------------------------------------------------

## 10. Implement UserDetailsService and UserDetails

Create a custom `UserDetailsService` implementation that uses the
application's repository to find a user by email.

``` java
@Service
@RequiredArgsConstructor
public class CustomUserDetailsServiceImpl
        implements UserDetailsService {

    private final UserRepository userRepository;

    

    @Override
    public UserDetails loadUserByUsername(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() ->
                new UsernameNotFoundException("User not found"));

        return new CustomUserDetailsImpl(user);
    }
}
```

`CustomUserDetailsImpl` should expose the values Spring Security needs,
for example:

-   user ID (for application use);
-   email as username;
-   encoded password;
-   authorities derived from the user's role.

Keep the encoded password out of API responses and avoid logging it.

------------------------------------------------------------------------

## 11. Create JwtUtils

Create a Spring-managed component responsible for generating and
validating tokens.

Typical configuration properties:

``` properties
jwt.expiration.time=900000
jwt.secret=${JWT_SECRET}
```

-   `jwt.expiration.time` is an example lifetime in milliseconds (15
    minutes).
-   `jwt.secret` should come from a secure environment variable or
    secret store.
-   For HS256, use a sufficiently strong key. Do not use a short
    human-readable password as the signing key.

For JJWT 0.13.x, a symmetric key can be created from suitable key bytes:

``` java
SecretKey key = Keys.hmacShaKeyFor(secretBytes);
```

The byte array must contain sufficient cryptographic key material for
the selected algorithm. 

### 11.1 Generate a signed JWT

Conceptual steps:

1.  Create a builder using `Jwts.builder()`.
2.  Set the subject, such as the user's email.
3.  Set issued-at and expiration timestamps.
4.  Add required custom claims, such as `user_id` and `user_role`.
5.  Sign with the secret key.
6.  Call `compact()` to serialize the token into its compact string
    form.

Example for JJWT 0.13.x:

``` java
String token = Jwts.builder()
    .subject(user.getEmail())
    .issuedAt(new Date())
    .expiration(expiryDate)
    .claims(Map.of(
        "user_id", user.getId(),
        "user_role", user.getRole()
    ))
    .signWith(secretKey)
    .compact();
```

The exact claim names and types must match what the application expects
when validating the token.

### 11.2 Validate and parse a signed JWT

With JJWT 0.13.x, the typical parsing flow is:

``` java
Claims claims = Jwts.parser()
    .verifyWith(secretKey)
    .build()
    .parseSignedClaims(token)
    .getPayload();
```

Parsing a signed claims JWT verifies its signature and validates
standard time constraints such as expiration. The parser also checks
that the token is structurally valid.

Depending on the application, validate additional claims such as issuer
and audience. Catch expected JWT parsing/validation exceptions at the
appropriate boundary and treat an invalid token as unauthenticated.

------------------------------------------------------------------------

## 12. Create the login endpoint

The login endpoint accepts credentials in a DTO, authenticates them
through `AuthenticationManager`, and issues a JWT on success.

Example request:

``` json
{
  "email": "candidate@example.com",
  "password": "user-supplied-password"
}
```

A successful response commonly uses `200 OK` and returns an
authentication response DTO containing the token and any non-sensitive
response information.

A failed login commonly returns `401 Unauthorized` with a generic
message such as `Invalid email or password`.

### 12.1 Authenticate using AuthenticationManager

``` java
Authentication requestAuthentication =
    new UsernamePasswordAuthenticationToken(
        request.getEmail(),
        request.getPassword()
    );

Authentication authenticated =
    authenticationManager.authenticate(requestAuthentication);
```

Internally:

``` text
Login Controller
       |
       v
AuthenticationManager
       |
       v
ProviderManager
       |
       v
DaoAuthenticationProvider
       |
       v
UserDetailsService.loadUserByUsername(...)
       |
       v
UserDetails
       |
       v
PasswordEncoder.matches(...)
       |
       v
Authenticated Authentication object
```

On success, the returned `Authentication` contains the authenticated
principal and authorities. The controller can use the principal to
obtain the user information needed to generate the JWT.

### 12.2 Generate and return the token

After successful authentication:

1.  Obtain the authenticated principal.
2.  Read the required user ID, email and role.
3.  Generate a signed JWT using `JwtUtils`.
4.  Return it in the authentication response.

Do not generate a token if authentication fails.

------------------------------------------------------------------------

## 13. Client-side token handling

After sign-in, a browser client must send the token with requests to
protected endpoints.

### Option A --- Authorization header

``` http
Authorization: Bearer <JWT>
```

The client can keep the token in memory or use browser storage,
depending on the application's threat model. `localStorage` and
`sessionStorage` are accessible to JavaScript; an XSS vulnerability can
expose tokens stored there.

### Option B --- HttpOnly cookie

A cookie can be configured with attributes such as:

-   `HttpOnly` --- JavaScript cannot read the cookie through
    `document.cookie`.
-   `Secure` --- sent only over secure HTTPS connections.
-   `SameSite` --- controls when the browser sends the cookie in
    cross-site contexts.

A cookie is sent automatically when its domain, path, expiry and
SameSite rules permit it. The server must set it explicitly; merely
storing a JWT in a cookie does not configure this behavior.

**CSRF warning:** Cookies are automatically attached by browsers in
applicable requests. Therefore, cookie-based authentication needs an
appropriate CSRF defense. `SameSite` is useful defense-in-depth, but do
not assume it replaces every CSRF control in every deployment.

------------------------------------------------------------------------

## 14. Create a custom JWT verification filter

For a l custom JWT implementation, create a filter
extending `OncePerRequestFilter`.

``` java
public class CustomJwtVerificationFilter
        extends OncePerRequestFilter {
    // Inject JwtUtils and any required dependencies.
}
```

`OncePerRequestFilter` is designed to ensure a filter is invoked once
per request dispatch in the usual case; async and error dispatch
behavior can be configured and should not be interpreted as an
unconditional guarantee for every possible dispatch.

### 14.1 Filter responsibilities

In `doFilterInternal(...)`:

1.  Read the `Authorization` header.
2.  If there is no bearer token, normally continue the chain. Public
    endpoints and other authentication mechanisms may still be handled
    later.
3.  If a bearer token is present, extract it.
4.  Validate and parse the token using `JwtUtils`.
5.  Read the required claims, such as user ID, role and subject/email.
6.  Create a principal representation and an authenticated
    `Authentication` object.
7.  Put the authentication into a `SecurityContext`.
8.  Continue the filter chain.

Conceptual code:

``` java
String header = request.getHeader(HttpHeaders.AUTHORIZATION);

if (header == null || !header.startsWith("Bearer ")) {
    filterChain.doFilter(request, response);
    return;
}

String token = header.substring(7);

// Validate token and extract claims.
// Build an authenticated Authentication object.
// Store it in a SecurityContext.

filterChain.doFilter(request, response);
```

### 14.2 Create the authenticated Authentication

For example:

``` java
Authentication authentication =
    new UsernamePasswordAuthenticationToken(
        customPrincipal,
        null,
        authorities
    );

SecurityContext context = SecurityContextHolder.createEmptyContext();
context.setAuthentication(authentication);
SecurityContextHolder.setContext(context);
```

The three-argument `UsernamePasswordAuthenticationToken` constructor
creates an authenticated token. Only use it after successfully
validating the token and establishing the principal and authorities.

### 14.3 Invalid or expired JWT

If a token is supplied but is invalid or expired, the request should not
be treated as authenticated.

A filter can clear the security context and delegate failure handling to
an `AuthenticationEntryPoint`, or write a suitable 401 response itself.
Using the configured entry point helps keep the API's error format
consistent.

Do not silently ignore a malformed bearer token and proceed as though it
were a request with no credentials: that can make failure behavior
confusing. Ensure the request cannot gain access as an authenticated
user.

### 14.4 Register the filter

A common placement for a custom JWT verification filter is before
`UsernamePasswordAuthenticationFilter`:

``` java
http.addFilterBefore(
    customJwtVerificationFilter,
    UsernamePasswordAuthenticationFilter.class
);
```

This ensures JWT processing occurs early enough to establish the
`SecurityContext` before authorization is evaluated.

For a custom JWT filter, also ensure that it is not unintentionally
added twice through Servlet-container registration.

------------------------------------------------------------------------

## 15. Testing sequence

Use a safe development/test database. Do not drop a database or change
credentials in a shared or production environment.

A possible test sequence for a Healthcare application:

1.  Start the application with the intended database configuration.
2.  Ensure test users have BCrypt-encoded passwords in the database.
3.  Call a public endpoint, such as `GET /companies`, and verify that it
    is accessible without a token if configured with `permitAll()`.
4.  Call a protected endpoint, such as `POST /companies`, without a token.
    Verify that the API returns the expected authentication response
    (commonly 401).
5.  Sign in using an ADMIN account and obtain a JWT.
6.  Send the token using Swagger's **Bearer** authorization option.
7.  Call `POST /companies` again. Verify that the ADMIN-authorized request
    succeeds.
8.  Try an endpoint restricted to ROLE_COMPANY (PUT ) using the ADMIN token. Verify
    that the result is 403 if the ADMIN does not have that authority.
9.  Sign in using a candidate  account, obtain a token, and retry the
    candidate-authorized endpoint.
10. Test invalid, malformed and expired tokens. Verify that they are
    rejected.

**Testing distinction:**

-   No token / invalid token on a protected endpoint: normally **401**.
-   Valid token but insufficient role: **403**.
-   Valid token with the required role: request proceeds to the
    controller.

------------------------------------------------------------------------


