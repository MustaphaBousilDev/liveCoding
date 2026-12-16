# Spring Boot Basic Authentication Guide

## 1. What is Basic Authentication?
**Basic Authentication** is a simple HTTP authentication scheme where a client sends a username and password encoded in **Base64** inside the `Authorization` header of every HTTP request:

```http
Authorization: Basic dXNlcjpwYXNzd29yZA==
```

* **Security Note:** Because Base64 is an encoding scheme (not encryption) and can be easily decoded, Basic Authentication must always be used over **HTTPS** in production environments.

---

## 2. Basic Setup (In-Memory Authentication)

### Step 1: Add Spring Security Dependency
Add `spring-boot-starter-security` to your `pom.xml` (Maven):

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

### Step 2: Configure `SecurityFilterChain` (Spring Boot 3.x+)
Create a configuration class to enable HTTP Basic authentication and define an in-memory user for testing:

```java
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF for stateless REST APIs
            .csrf(csrf -> csrf.disable())
            // Require authentication for all endpoints except /public/**
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/public/**").permitAll()
                .anyRequest().authenticated()
            )
            // Enable HTTP Basic Authentication
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails user = User.builder()
            .username("admin")
            .password(passwordEncoder().encode("secret123"))
            .roles("USER")
            .build();

        return new InMemoryUserDetailsManager(user);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

### Step 3: Create a Sample Controller
```java
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DemoController {

    @GetMapping("/public/hello")
    public String publicEndpoint() {
        return "This is accessible without credentials.";
    }

    @GetMapping("/api/secure")
    public String secureEndpoint() {
        return "You have successfully authenticated!";
    }
}
```

---

## 3. How Credentials Are Sent (`curl` & HTTP Headers)

### Where Credentials Go
* Credentials are **never** sent in the request body.
* They are always sent in the **`Authorization` HTTP Header**, even on `POST`/`PUT` requests that include a JSON body.

### Understanding `curl -u admin:secret123`
The `-u` (`--user`) flag is a convenience shortcut in `curl`. When you run:
```bash
curl -u admin:secret123 http://localhost:8080/api/secure
```
`curl` automatically:
1. Combines username and password with a colon: `admin:secret123`
2. Encodes the string into Base64: `YWRtaW46c2VjcmV0MTIz`
3. Attaches it as an HTTP header: `Authorization: Basic YWRtaW46c2VjcmV0MTIz`

### Raw HTTP Request Over the Network
```http
GET /api/secure HTTP/1.1
Host: localhost:8080
Authorization: Basic YWRtaW46c2VjcmV0MTIz
Accept: */*
```

### Common `curl` Examples

**1. `GET` Request:**
```bash
curl -X GET http://localhost:8080/api/secure   -u admin:secret123
```

**2. `POST` Request with JSON Body:**
```bash
curl -X POST http://localhost:8080/api/users   -u admin:secret123   -H "Content-Type: application/json"   -d '{"name": "John", "role": "Developer"}'
```

**3. Inspect Headers with Verbose Mode (`-v`):**
```bash
curl -v -u admin:secret123 http://localhost:8080/api/secure
```

### Why Base64 Is Used (And When You Encode Manually)
* **Why HTTP requires Base64:** HTTP headers only support safe ASCII characters. Base64 ensures passwords containing spaces, colons, or special symbols do not break the HTTP header format.
* **Manual encoding:** You do **not** manually encode to Base64 when using `curl -u`. You only encode manually in clients lacking built-in Basic Auth helpers (such as JavaScript `fetch()`):

```javascript
const credentials = btoa("admin:secret123");

fetch("http://localhost:8080/api/secure", {
  headers: {
    "Authorization": `Basic ${credentials}`
  }
});
```

---

## 4. Database Authentication (Multiple Users with JPA)

In production applications, you are not limited to a single hardcoded user. You replace `InMemoryUserDetailsManager` with a custom `@Service` implementing `UserDetailsService` that queries your database.

### Step 1: User Entity (`UserEntity.java`)
```java
@Entity
@Table(name = "users")
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password; // Must be stored BCrypt-encoded in the DB!

    private String role; // e.g., "USER" or "ADMIN"

    // Getters and Setters
}
```

### Step 2: Repository (`UserRepository.java`)
```java
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByUsername(String username);
}
```

### Step 3: Custom `UserDetailsService` (`CustomUserDetailsService.java`)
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
            .password(user.getPassword()) // Already BCrypt hashed in DB
            .roles(user.getRole())
            .build();
    }
}
```

### Step 4: Updated `SecurityConfig.java` (Remove In-Memory Bean)
**Important:** Do **not** pass `loadUserByUsername` into the old `userDetailsService()` `@Bean` method. Instead, **completely delete** the `userDetailsService()` `@Bean` from `SecurityConfig`.

* Because `CustomUserDetailsService` implements `UserDetailsService` and is annotated with `@Service`, Spring Boot automatically detects and wires it.
* Keeping both `InMemoryUserDetailsManager` and `CustomUserDetailsService` causes a startup conflict due to duplicate `UserDetailsService` beans.

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/public/**").permitAll()
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    // userDetailsService() @Bean is removed; Spring automatically uses CustomUserDetailsService

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

### How Automatic Wiring Works
1. Client sends `curl -u john:mypassword http://localhost:8080/api/secure`.
2. Spring Security sees `httpBasic` enabled and searches for a `UserDetailsService` bean.
3. Spring automatically finds `CustomUserDetailsService` and invokes `loadUserByUsername("john")`.
4. Spring compares the incoming raw password against the BCrypt-hashed password stored in your database.
5. **Database Password Rule:** Always encode raw passwords using `passwordEncoder.encode(rawPassword)` before saving users to the database.
