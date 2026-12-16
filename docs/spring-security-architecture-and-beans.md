# Spring Security Architecture & Auto-Configuration Guide

## 1. What Happens Immediately When You Add `spring-boot-starter-security`?

The moment you add `spring-boot-starter-security` to your `pom.xml` (or `build.gradle`) and start your application—**without writing a single line of security code**—Spring Boot's auto-configuration (`SecurityAutoConfiguration` and `UserDetailsServiceAutoConfiguration`) activates and enforces a "secure-by-default" posture:

1. **Every Endpoint Is Locked Down:** All HTTP endpoints (`/**`) require authentication (`anyRequest().authenticated()`).
2. **Default User Created:** Spring Boot creates an in-memory `UserDetailsService` with:
   * **Username:** `user`
   * **Password:** A randomly generated UUID printed in your console logs on every startup:
     ```text
     Using generated security password: 8f4e2a1b-9c3d-4e5f-8a1b-2c3d4e5f6a7b
     ```
3. **Default Login Mechanisms Enabled:**
   * **Form Login:** Browser visits are redirected to a built-in HTML `/login` page.
   * **HTTP Basic Authentication:** API clients (`curl`, Postman) can send `Authorization: Basic ...` headers directly to endpoints.
4. **CSRF Protection Enabled:** Cross-Site Request Forgery (CSRF) protection is turned **ON** by default. Any state-changing request (`POST`, `PUT`, `DELETE`, `PATCH`) without a CSRF token is rejected with `403 Forbidden`.
5. **Security Headers Added:** Response headers like `X-Content-Type-Options`, `X-Frame-Options`, and `Cache-Control` are automatically injected to protect against common web attacks.

---

## 2. What We Override in `SecurityConfig` and Why

In real-world REST APIs, the default settings are too restrictive or unsuitable for production. Creating a `@Configuration` class with `@EnableWebSecurity` lets you selectively override Spring Boot's defaults:

| Default Behavior | What We Override | Why We Override It |
| :--- | :--- | :--- |
| **All endpoints require login** | `.authorizeHttpRequests(...)` with `.permitAll()` or `.hasRole(...)` | Public pages, health checks, registration endpoints, and documentation (Swagger) must be accessible without credentials, while admin routes need stricter role checks. |
| **CSRF protection is ON** | `.csrf(csrf -> csrf.disable())` | CSRF protects browser cookie/session-based forms. Stateless REST APIs using HTTP Basic Auth or JWTs do not rely on browser session cookies, so CSRF blocks legitimate `POST`/`PUT`/`DELETE` API calls. |
| **Form Login + Basic Auth both ON** | `.httpBasic(Customizer.withDefaults())` (omitting `.formLogin()`) | REST APIs return `401 Unauthorized` JSON/status responses rather than redirecting clients to an HTML `/login` page. |
| **Single random user (`user` + UUID)** | Custom `UserDetailsService` (`@Service`) or `InMemoryUserDetailsManager` | A random password that changes on every server restart cannot be used by real clients. Production apps need persistent users stored in a database. |
| **No custom password encoder bean** | `@Bean PasswordEncoder` (`BCryptPasswordEncoder`) | Passwords must be securely hashed using a strong one-way adaptive hashing algorithm (BCrypt) before storage and comparison. |

---

## 3. How Spring Security Beans Work Together (Under the Hood)

Spring Security is built on a chain of Servlet Filters and modular Beans. When you define your own beans, Spring Boot backs off its default auto-configured beans (`@ConditionalOnMissingBean`) and wires yours together automatically.

### The Core Beans & Their Roles

1. **`SecurityFilterChain` (`@Bean`)**
   * **Role:** The traffic controller / rulebook.
   * **What it does:** Intercepts every incoming HTTP request *before* it reaches your `@RestController`. It checks URL rules (`authorizeHttpRequests`), extracts credentials (via `BasicAuthenticationFilter`), and decides whether to allow, challenge (`401`), or forbid (`403`) the request.

2. **`AuthenticationManager` (Auto-configured by Spring)**
   * **Role:** The authentication coordinator.
   * **What it does:** Receives the extracted username and raw password from the filter chain and delegates verification to an `AuthenticationProvider` (typically `DaoAuthenticationProvider`).

3. **`DaoAuthenticationProvider` (Auto-configured by Spring)**
   * **Role:** The verification engine that bridges your user store and password encoder.
   * **What it does:** Coordinates the lookup and password check by calling two beans you provide: `UserDetailsService` and `PasswordEncoder`.

4. **`UserDetailsService` (`@Service` or `@Bean`)**
   * **Role:** The user lookup bridge.
   * **What it does:** Implements `loadUserByUsername(String username)`. It fetches the user record (from a database via JPA or from memory) and returns a `UserDetails` object containing the username, **hashed password**, and roles/authorities.

5. **`PasswordEncoder` (`@Bean`)**
   * **Role:** The cryptographic verifier.
   * **What it does:** Takes the raw password sent by the client and compares it against the BCrypt-hashed password returned by `UserDetailsService` using `passwordEncoder.matches(rawPassword, encodedPassword)`.

---

### End-to-End Request Flow Diagram

```text
Incoming Request: GET /api/secure
Header: Authorization: Basic YWRtaW46c2VjcmV0MTIz
       │
       ▼
┌──────────────────────────────────────────────────────────┐
│ 1. SecurityFilterChain (BasicAuthenticationFilter)       │
│    - Sees /api/secure requires .authenticated()          │
│    - Decodes Base64 header -> ("admin", "secret123")     │
└──────────────────────┬───────────────────────────────────┘
                       │ Passes credentials token
                       ▼
┌──────────────────────────────────────────────────────────┐
│ 2. AuthenticationManager -> DaoAuthenticationProvider    │
└──────────┬───────────────────────────────────┬───────────┘
           │                                   │
           ▼                                   ▼
┌───────────────────────────────┐   ┌───────────────────────────────┐
│ 3. UserDetailsService         │   │ 4. PasswordEncoder            │
│    loadUserByUsername("admin")│   │    matches(                   │
│    -> Queries DB / Memory     │   │      "secret123",             │
│    -> Returns UserDetails     │   │      "$2a$10$hashedPassword"  │
│       (with hashed password)  │   │    ) -> true / false          │
└───────────────────────────────┘   └───────────────────────────────┘
                       │
                       ▼
          ┌─────────────────────────┐
          │ 5. Authorization Check  │
          └──────┬───────────┬──────┘
       Valid     │           │ Invalid / Missing
                 ▼           ▼
       ┌──────────────┐   ┌────────────────────┐
       │ 200 OK       │   │ 401 Unauthorized   │
       │ (Controller) │   │ (Blocked by Filter)│
       └──────────────┘   └────────────────────┘
```

---

## 4. Complete Minimal Production-Ready Bean Wiring

When all pieces are combined, your configuration relies on just three components working seamlessly together:

### A. `SecurityConfig.java` (Defines `SecurityFilterChain` & `PasswordEncoder`)
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/public/**", "/api/auth/register").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

### B. `CustomUserDetailsService.java` (Provides `UserDetailsService`)
```java
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserEntity user = userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return User.builder()
            .username(user.getUsername())
            .password(user.getPassword())
            .roles(user.getRole())
            .build();
    }
}
```

### Key Takeaway on Bean Rules
* **Never define two `UserDetailsService` beans:** Do not keep an `@Bean UserDetailsService` inside `SecurityConfig` if you already have a `@Service CustomUserDetailsService`. Spring Boot automatically discovers your `@Service` class and injects it into `DaoAuthenticationProvider`.
* **Always register a `PasswordEncoder` bean:** Without a `PasswordEncoder` bean, Spring Security does not know how to verify hashed passwords from your database and will throw an `IllegalArgumentException: There is no PasswordEncoder mapped for the id "null"`.
