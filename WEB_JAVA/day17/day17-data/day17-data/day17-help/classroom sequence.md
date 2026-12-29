Spring Security Development Steps
1. Add spring security starter to your existing backend application.
2. Replace generated credentials  by custom properties
- application.properties 
3. Create a Configuration class 
- to customize spring security
XML configuration file -> Java Class @Configuration
<bean> - @Bean method level annotation
3.1 Configure spring security filter chain
3.2 Disable CSRF Protection
3.3 Disable HttpSession creation
3.4 Disable Form based authentication
3.5 Supply authentication & authorization rules.

4. Test
4.1 Test public end points (swagger , GET /companies)
4.2 Test authenticated end point - GET /companies/{id}
- SC 401 
Add Basic Auth (username & password - application.properties)
- SC 200
4.3 Test add company 
POST /companies 

Test Delete company details
DELETE /companies
- Basic Auth + ROLE_ADMIN
Reference - spring_security1


5. Replace In memory based User details by DB
- Data access Technology 
 - Spring Data JPA
Refer - spring_security2

6. Create custom implementation class of
- UserDetailsService 
Functional interface
-public UserDetails loadUserByUsername(String username|email) throws UsernameNotFoundException

NOTE
-Any time using role based APIs - hasRole , hasAnyRole
 - DO NOT add ROLE_ prefix - since Spring security adds it by default.

Any time using authority based APIs - hasAuthority , hasAnyAuthority,GrantedAuthority , SimpleGrantedAuthority
 - DO  add ROLE_ prefix 

7. In case of username found 
- Return custom implementation of UserDetails interface
Eg. CustomUserDetails
Implement 3 methods
- getUsername():String , getPassword() : String , getAuthorities :Collection<? extends GrantedAuthority>

 GrantedAuthority implemented by
SimpleGrantedAuthority
public SimpleGrantedAuthority(String authority)


8. Why replace Basic Authentication by JWT ?

8.1 It uses very mild encoding scheme- Base64 encoding
- any attacker can use Base 64 decoding & can get password !!!!!!
8.2 username:password 
 - had to be sent in every request (since HttpSession disabled- stateless)
 - results in to a select query on DB to find out user's role (Granted Authority)



Instead use pure stateless form of authentication- JWT

1. Add JWT dependencies
1.5 Remove Basic Auth Filter 
- from Spring sec filter chain configured in sec config class
2. JWT Creation 
2.1 UserController (prog supplied)
- POST /users/signin
2.2 UserService 

2.3 Inject dependency 
- AuthenticationManager (spring supplied)
2.4 (Before injecting 
- configure AuthenticationManager as spring bean 
 - In @Configuration class , @Bean method )
2.5 From UserService 
 - call authenticate(Authentication req) method of AuthenticationManager.

3. Handle Authentication Exception
 - in global exception handler

4. In case of authentication success 
- create JWT and send it to the client.

5. Use JwtUtils 
- a helper class
 - generate token
 - verify the token

6. Dependencies
- Secret Key  (Symmetric key algorithm-HMAC  SHA 256 ) 
 - same key will be used for signing as well as verification
- JWT expiration time  
 msec
-
Use 
@Value("static value | dynamic value using SpEL")
private  String secretKey

@Value("static value | dynamic value using SpEL")
private  long expTime


Steps in creating JWT
- Create JWTS builder
- add standard & custom claims
- sign it with Secret Key
- compact -> create JWT


{
  "userId": 2,
  "fullName": "Rama Patil",
  "email": "rama@gmail.com",
  "role": "ROLE_CANDIDATE",
  "jwts": "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJyYW1hQGdtYWlsLmNvbSIsImlhdCI6MTc5ODQzNzk3MSwiZXhwIjoxNzk4NDQ1MTcxLCJ1c2VyX2lkIjoyLCJ1c2VyX3JvbGUiOiJST0xFX0NBTkRJREFURSJ9.v-4H2jJcTxJjvps5TKjdBGDaDgTGd9n_NPjt-PCYkt7aY0ypuaAPWcBqGXIZG-iulruUNP_z6NaMr83GVU9E4w"
}


7. REST client (front end) sends 
JWTS can be sent in 2 different ways
1. Send JWT in the request authorization header 
Bearer signed JWT
(CSRF protection is not required!)

OR

2. Send JWT via HTTP only Cookie - secured (HTTPS)
- same site .
- Enable CSRF protection 
 - Front end has to send 
  - CSRF Token(state changing APIs) & JWT

3. Since Spring security doesn't offer readymade JWT verification filter 
- create custom filter & add it in the spring sec filter chain 
 - before any of the authentication filters (i.e before UsernamePasswordAuthenticatinFilter)

4. Steps in writing custom filter

































What are defaults offered by Spring Security out of box ?
1. Spring secures all endpoints
(It puts entire application under authentication lock)
2. Supplies default user details
user & randomly generated password (changes upon app restart)
3. Supports Form based authentication
- Supplies default login & logout pages
- suitable for MVC web applications (SSR view layer)
4. Supports Http Basic Authentication scheme.
What is it ?
4.1 REST client tries to accèss secured endpoint
4.2 Backend (powered by Spring security) 
- sends Resp header WWW_Authenticate : Basic
SC 401 => un authorized
4.3 REST client has to add request header
Authrorization - Basic Base 64 encoded username:password
4.4 REST Server (Spring sec) verifies them 
-allows the access to the protected endpoint
SC 2XX
- SC 401 (in case of bad credentials)

5. Offers readymade protection against CSRF attack
(Cross Site Request Forgery)
- As a result , after authentication , client can access GET endpoints BUT any other state changing are inaccessible.
Attack
- User logs in to back 
-> bank sends back jsessionid in form of cookie (session id token)
-> browser automatically sends this cookie in all further requests 
-> bank allows the access
-> user clicks on malicious links/buttons /pop ups 
-> hacker sends the request , with his back account no
-> browser still sends this cookie in this forged request coming hacker's site
-> hacker gets the access 

Protection
- CSRF protected web sites(including Spring security)
 - generate CSRF token & send it to client
- Front end application stores it in JS variable & explicitly sends it in the request header.
- Backend verifies it & in case of success , grants the access to the end point.

Is this CSRF protection typically  required in a stateless backend of full stack application ?

NO 
In REST APIs , typically
- Disable HttpSession tracking 
-> No JSESSIONID cookie 
-> CSRF attacker CAN NOT forge the request here after








{
    "headerName": "X-CSRF-TOKEN",
    "parameterName": "_csrf",
    "token": "Xsg_7iykRjRH0i_PeQo8V-vUjctTrhuAy3LLqm3TiZNa1v1CP6la3Rmdfw1q5R_3HCcIZtPjoKkxl3mt-hH_nVvmv6FtsJl7"
}




 
