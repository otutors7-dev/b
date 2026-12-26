Internal Flow

After adding Spring security dependencies 
1. WC starts life cycle of DelegatingFilterProxy (Servlet Filter)
-> doFilter
(Bridge between Servlet Filters & Spring managed beans)
2. Delegates request handling
-> FilterChainProxy
3. Chooses spring sec filter chain 
-> delegates the request handling to it

4. In case of form based authentication
- UsernamePasswordAuthenticationFilter is chosen by default
Use case - Spring MVC web app

5. For securing the back end 
- disable it (since backend doesn't render the form - view)

6. Instead use BasicAuthenticationFilter
Basic Auth Flow
6.1 When REST client tries to access protected end point
-> Backend (Spring sec - Basic Auth)
-> Send SC 401 + response header 
WWW-Authenticate Basic
6.2 REST client sends
request header - Authorization Basic Base64 encoded username:password

7. BasicAuthenticationFilter
 -> decodes username & password (using Base64 decoder)
 -> stores them in Authentication object
 -> Represents un authenticated user details

7.1 Authentication - i/f
BasicAuthenticationFilter creates instance of its implementation class
 -> UsernamepasswordAuthenticationToken(username , password)
 -> represents un verified user details

7.2 BasicAuthenticationFilter invokes AuthenticationManager's 
-> public Authentication authenticate(Authentication auth)
(i.e delegates req processing to AuthenticationManager - i/f
- implemented ProviderManager class)
i/p - un verified user details
o/p (in case of success) - verified user details

8. AuthenticationManager iterates over list of available Authentication Providers
- by calling supports(Class auth) method
- If the supports(..) returns true 
 - stops searching further  & delegates the authentication to the chosen AuthenticationProvider

API - AuthenticationProvider : i/f
Default implementation class supplied by spring security (w/o futher config)
 - DaoAutheticationProvider

- AuthenticationManager calls 
public Authentication authenticate(Authentication auth) of DaoAutheticationProvider


9. DaoAutheticationProvider's dependecies
- PasswordEncoder
- UserDetailsService

9.1 DaoAutheticationProvider calls
 - UserDetailsService 's method

UserDetailsService - Functional i/f
SAM - public UserDetails loadUserByUsername(String username|email) throws UsernameNotFoundException

10. UserDetailsService implemented by
- InMemoryUserDetailsManager (class)
 - user details (username , password , roles) are stored in memory.
 - not useful in real world apps

- JdbcUserDetailsManager (class)
 - user details are stored in DB
 - BUT has to use JDBC for data access

- NO readymade implementation class for JPA

10.1 Developer has to create custom implementation class
- CustomUserDetailsServiceImpl 
- to ret user details to the caller.

11. In case of user name not found 
 - throws the exception(UsernameNotFoundException)
 -> exc is delegated to -> DaoAuthProvider -> AuthMgr -> BasicAuthFilter
-> ExceptionTranslationFilter 
-> Sends SC 401 & aborts further processing.



12. In case of user name found 
- UserDetailsService returns 
 - UserDetails to the caller.

13. UserDetails i/f
Abstract Methods
public String getUsername()
public String getPassoword()
public Collection<? extends GrantedAuthority>  getAuthorities()

GrantedAuthority - core i/f used by Authorization Filter
Implemented by class 
 - public SimpleGrantedAuthority(String authority) 

- Developer has to create an implementation class(Eg. CustomUserDetailsImpl)
& implement above 3 methods
Eg. 
public Collection<? extends GrantedAuthority>  getAuthorities()
{
 return List.of(new SimpleGrantedAuthority(user.getUserRole()));
}

IMPORTANT - authority based APIs 
 - ROLE_ prefix
role based apis (eg. hasRole , hasAnyRole....) 
 - no ROLE_ prefix
 (it's implicitly added by spring sec.)


14. DaoAuthProvider verifies the password
-using PasswordEncoder

BCryptPasswordEncoder implements PasswordEncoder
- Uses BCrypt hashing algorithm
- Automatically generates salt
- Stores salt within the encoded password
- matches() extracts the salt,
-  hashes incoming password,
- compares hashes.

15. In case of password mismatch
- DaoAuthProvider throws 
 - BadCredentialsException -> delegated -> AuthMgr -> Basic Auth Filter -> Exc TranslationFilter 
- sends SC 401 & aborts.

16. In case of successful authentication 
 It returns
 - UsernamePasswordAuthenticationToken
 - whose principal is our Custom UserDetails.

Visualize this 
UsernamePasswordAuthenticationToken
(
    principal = CustomUserDetails,
    credentials = null,
    authorities = ROLE_ADMIN
)


17. BasicAuthFilter stores this Authentication object under
- Spring SecurityContextHolder 
(so that further filters can extract info, w/o performing the authentication all over again !)
Authentication over finally !!!!!!!!!!

18. Next important filter 
-> Authorization Filter

19. AuthorizationFilter delegates
-> AuthorizationManager (i/f)
-> Using Spring sec config class  ,
 developer has to configure auth rules (using RequestMatchers)
Eg. For applying to a job (POST /job-applications)
- ROLE_CANDIDATE

-> AuthorizationManager uses these rules + GrantedAuthority info from the stored Authentication object (from Spring sec ctx holder)
-> In case of invalid role (authority)
 -> throws AuthorizationException -> AuthorizationFilter -> ExceptionTranslationFilter 
-> Sends SC 403 & aborts

20. In case of authorization success 
Spring security FINALLY delegates the request to DispatcherServlet -> Rest Controllers 
-> Meaning client can access the secured end point.
-> Successful resp is rendered.

What is JWT 
JSON Web Token 
- stateless form of authentication
- industry standard  method 
  - for representing claims securely between two parties.

Refer for more details
 - day13_data\day13_help\Spring Security with JWT\JWT Details.txt

3 important parts of a JWT:

JWT structure

A JWT consists of three parts separated by dots:
Header.Payload.Signature


1. Header
The header contains the token type and signing algorithm.
{
  "alg": "HS256",
  "typ": "JWT"
}

This JSON is serialized and then Base64URL-encoded.

2. Payload
The payload contains the claims, such as the user's ID ,name , issued at ,expires at , role
{
  "user_id": 1,
  "user_role": "ROLE_CANDIDATE"
}

This JSON is also serialized and Base64URL-encoded.

3. Signature
The signature is calculated using the encoded header and payload:
HMACSHA256(
    Base64URL(Header) + "." + Base64URL(Payload),
    SecretKey
)

The resulting signature bytes are then Base64URL-encoded.



Why JWT ?
(Why replace Basic Auth Scheme by JWT ?)
1. In Basic Auth , in stateless architecture (REST API) , REST client needs to send username:password , in every request 
- highly un safe
- needs DB select query per every request (for authentication)

2. Base 64 encoding 
- mild concealment  (any one can find the password)

3. Not scalable & suitable 
 - in case of Microservices based architecture

4. Basic Authentication

Every request
↓
username/password
↓
Database lookup
↓
Password verification

Vs
JWT
Every request
↓
Token
↓
Verify signature
↓
Extract claims
↓
No database lookup required

So Better option is use JSON Web Token(JWT)
- Industry standard way of handling the claims between 2 parties (client & server)


JWT Flow
Dev Steps for Adding JWT Support in Spring Boot Application
1. Add spring security & JJWT dependencies in pom.xml
<!--spring security dependencies-->
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-security</artifactId>
		</dependency>
		<dependency>
			<groupId>org.springframework.security</groupId>
			<artifactId>spring-security-test</artifactId>
			<scope>test</scope>
		</dependency>
		<!-- https://mvnrepository.com/artifact/io.jsonwebtoken/jjwt-api -->
		<dependency>
			<groupId>io.jsonwebtoken</groupId>
			<artifactId>jjwt-api</artifactId>
			<version>0.13.0</version>
		</dependency>
		<dependency>
			<groupId>io.jsonwebtoken</groupId>
			<artifactId>jjwt-impl</artifactId>
			<version>0.13.0</version>
		</dependency>
		<dependency>
			<groupId>io.jsonwebtoken</groupId>
			<artifactId>jjwt-jackson</artifactId>
			<version>0.13.0</version>
		</dependency>

1.1  Add 2 custom properties in application.properties
- JWT expiration time (in msec)
- Symmetric secret key ( can be replaced by asymmetric as well) 
 
1.2 To create JWT secret key
 - Can generate it from 
  - https://jwtsecrets.com/ 


2. Create security package - under the base package
- Copy & edit  or create  Spring security configuration class , to customize spring security
- Add class level annotations
@Configuration : Java Configuration class 
@EnableWebSecurity
@EnableMethodSecurity

2.1 Configure spring bean to
 - customize spring security filter chain
@Bean 
 - SecurityFilterChain : HttpSecurity
 - disable CSRF protection
-  disable creation of HttpSession
 - public end points - permitAll - Eg.sign in , sign up, swagger
protected end points
 - only authenticate - authenticated
 - authentication +role based  authorization - hasRole - PATIENT - book appointment
 cancel appointment - hasAnyRole(PATIENT,DOCTOR)

2.2 Configure AuthenticationManager as spring bean
- in security configuration class (Via its provider - AuthenticationConfiguration)
- It will be used by UserController -> UserService -> for authentication.

2.3 Configure PasswordEncoder as spring bean
- in  security configuration class
 It will be Used by DaoAuthenticationProvider
  - to verify the incoming raw password against the encoded password stored in the database.
  - while registering a new user to encode the password before saving it.

3 .Create custom implementation class(CustomUserDetailsServiceImpl) of UserDetailsService interface.
 - Class level annotations
 @Service @Transactional
 - Dependency : UserRepository
 3.1 Implement the method 
 - public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException 
 - findByEmail returns  User Entity 

4. In order to return UserDetails from loadUserByUsername method 
 - Instead of making User entity class to implement UserDetails i/f & mixing up
- Better design 
 Create new class - CustomUserDetailsImpl implements UserDetails
Implement these methods
 - getUsername - email
 - getPassword - password
 - getAuthorities - List.of(SimpleGrantedAuthority)
CustomUserDetailsImpl holds
Principal information
- userId
- email
- encoded password
- role
- Granted Authorities

5. Create JwtUtils class under <security> package
- configure it as spring bean 
 - @Component  
- add @Slf4j
 - for logging
- inject value based dependencies
 - @Value("${jwt.expiration.time}")
	private long jwtExpirationTime;
 - @Value("${jwt.secret}")
	private String jwtSecret;
 - Declare a field
	private javax.crypto.SecretKey secretKey;

5.1 In init method (@PostConstruct - method level annotation)
 - Create symmetric secret key , using JJWT supplied helper class : Keys
 - Keys.hmacShaKeyFor(jwtSecret.getBytes());	


5.2 Add a method to  generate signed JWT

Steps   
  
   -  Create Jwts(a factory class) builder   - Jwts.builder()
    - set subject : email (.subject)
    - set issued at date
    - set expiry date
    - set custom Claims (user_id & role) , using claims(Map.of)
    - sign it with secret key
    - build the token. (compact()) -
       compact() serializes the JWT into a String

This method will be used by UserController , upon successful sign in , to send  JWT to client

5.3 Add a method to verify token 
Steps 
   1. Create a builder for Jwts parser  (Jwts.parser())
   2. Verify it with same secret key (verifyWith(key))
   3. Build parser (build)
   4. Parse signed claims (parseSignedClaims(jwt))
   parseSignedClaims(jwt) 

    Verifies
  -  Signature
  - Expiration
  - JWT structure
  - Tampering
   5. Get Claims  - (getPayload()) 
   6. Return Claims to the caller

This method will be used by Custom JWT Verification filter , if user is trying to access secured end point(once per request)
				

6. Create or modify
 -  UserController (In your project you can separate it as AuthenticationController as well )
 - Dependencies
  - AuthenticationManager
  - JwtUtils
Or 
add this logic in UserService 


6.1  User sign in endpoint
URI - /users/signin
Method - POST  
 
Payload in request body - email , password  in  AuthRequest - DTO
Success Resp -SC 201(JWT created)  Auth Resp DTO (jwt , message)
Failure Resp - SC 401 ApiResp DTO(status :  failure , timestamp , message)

Steps 
 1. Create Authentication(interface) object (instance of UsernamePasswordAuthenticationToken class) 
   - to store - email & password
Eg. Authentication auth=new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword());

2. Call AuthenticationManager's authenticate
Eg.  Authentication fullyAuth = authenticationManager.authenticate(auth);
 
 Internal working - 
-> AuthenticationManager calls supports , followed by authenticate method on 
-> DaoAuthenticationProvider  
 -> DaoAuthenticationProvider  
  calls  user details service's loadUserByUsername to get UserDetails 
loadUserByUsername()
↓
returns UserDetails to DaoAuthenticationProvider
↓
PasswordEncoder.matches(rawPassword,encodedPassword)
 AuthenticationManager then  internally calls
 -> success -> returns fully populated authentication object
  - Contains Principal as (Principal here , in the successful return path represents fully authenticated user)
   - UserDetails implemented by CustomUserDetailsImpl 
    containing email , password - null , Collection<GrantedAuthoriy>
 -> AuthenticationManager returns it to user controller

3.  In case successful authentication ,
-    To Create JWT & send it to the REST client in auth response.
- Call JwtUtils' generate token method
- Return the response to the client

7. Test User sign in endpoint (in swagger)
 - in case of successful authentication 
 - JWT should be seen in response.


8. In JS client (eg React Client)
 - store this token in local | session storage | Best is - HttpOnly Cookie(Hacker's JS cannot read it) , Secure ->  only over HTTPS, SameSite=Strict → CSRF protection
 - Any time clnt is making a request to the secured end point ,
  send this token (using React Interceptor) , in Authorization header (Or will get sent automatically if stored in cookie)
-> to the server.

9. Since there is no readymade filter for JWT  verification
Create custom JWT filter 
 -  to intercept every incoming request.
Steps 
 1. Create a class extending from OncePerRequestFilter (this filter is called once per every request)
 - Dependencies
  - JwtUtils  (to validate JWT)
  -(Optional) Jackson supplied JsonMapper class  for converting DTO -> JSON

 2. Implement method
 - protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException
  - Check if  token exists , if yes extract it from Authorization Header.
  - Validate Token from JwtUtils & get the Claims in the token.
   - In case of success(i.e no exception) , wrap custom claims & email in the CustomUserDetailsImpl object (implementOR Of  UserDetails interface)
    - API claims.get(String name , Class class)
 	- userId,role , getSubject()- email	
    -Create Authentication object 
     - UsernamePasswordAuthenticationToken with
      - Principal - CustomUserDetailsImpl 
      - credentials (password) - null,
      - Collection of GrantedAuthority						 
    - store this  authentication object under Spring Security Context (SecurityContextHolder)
    - delegate request handling to the next filter in the chain (logically AuthorizatioFilter)
	- filterChain.doFilter(request, response);
   In case of failure(in catch block)
    - Clear security context
	SecurityContextHolder.clearContext();
    - set response status code - SC 401
	response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    - set response content type - application/json
	response.setContentType("application/json");
    - create ApiResponse DTO with error message
	ApiResponse resp=new ApiResponse("Failed", e.getMessage());
    - Convert DTO -> JSON & write the response to the client.
	response.getWriter().write(objectMapper.writeValueAsString(resp));   


10. Add custom JWT validation filter before 
 UsernamePasswordAuthenticationFilter
 - in spring security configuration class.




11 Testing sequence - 
1. drop database healthcare
2. Change DB password
3. Run application(as Spring boot app)
 - HealthcareMonolithicJWT
4. Open swagger
5. Run End point on user-controller
 Encrypt Password of all users (PATCH)
table users
 - confirm encoded passwords

6. Run public endpoint
doctor-controller
Get all doctors
 - should show you list of all doctors (confirms permitAll)
7. Try to access - Secured end point 
 patient-controller
 Get all patients (accessible only by admin)
 Should get you
 Access Denied ! (SC 403)
8. User sign in 
 - with admin credentials & get a token.
 - Add this token (Authorize with Bearer Token)
- Run again 
  Get all patients  
  - should show you list of patients.
9. Similarly can try for other secured end points.
 Try Booking an appointment
 - Access Denied ! (SC 403)
 User sign in 
 - with patient credentials & get a token.
 - Add this token (Authorize with Bearer Token)
- Run again  & should succeed .





