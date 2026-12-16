# Live coding playbook — code + English narration

Goal: every ticket, you **type** the solution and **talk** like you would in a remote interview (screen share + microphone).

---

## Script you can reuse every ticket

### 1. Start (30–60 seconds)

Say one of these (pick what fits):

- *"Let me repeat the requirement in my own words to make sure I understood…"*
- *"I'll implement this with a classic **layered architecture**: controller for HTTP, service for business logic, and an in-memory store for now — no database so we stay fast in the interview."*
- *"I'll aim for **clear REST URLs**, correct **HTTP verbs**, and meaningful **status codes**."*

### 2. While coding (rotate these)

| Moment | Phrase |
|--------|--------|
| New class | *"I'm creating a **\{Controller/Service/Record\}** — its responsibility is …"* |
| Field / constructor | *"Spring will **inject** this dependency through the constructor — that's the style I prefer for testability."* |
| Endpoint | *"This maps to **\{METHOD\} \{path\}**. On success I'll return **\{status\}** because …"* |
| Validation | *"I'll validate input at the boundary using **Bean Validation**, so invalid requests fail fast with **400**."* |
| Error case | *"If the resource doesn't exist, I'll throw a domain exception and map it to **404** in a central handler."* |
| Naming | *"I'm using a **\{name\}** because it reads clearly in the API contract."* |

---

## Controller & endpoints — say this as you type

Use this as a **checklist**: one short sentence per step. Pause is OK — say *"I'm adding the mapping annotation for GET all books…"* instead of silence.

### A. Create the controller class

| You type | Say this (example) |
|----------|-------------------|
| New file `BookController.java` in `web` package | *"I'm adding the **web layer** — this class only deals with HTTP, not business rules."* |
| `public class BookController` | *"I'll name it **BookController** — it owns the **/api/books** resource from the HTTP side."* |

### B. Class-level annotations

| Annotation | Say this |
|------------|----------|
| `@RestController` | *"**@RestController** marks this as a Spring MVC controller, and every handler method writes JSON directly to the response body — it's **@Controller** plus **@ResponseBody**."* |
| `@RequestMapping("/api/books")` | *"I'm setting a **base path** for this resource so method mappings stay short and consistent."* |

Optional if they ask about versioning:

- *"In a bigger API I might use **/api/v1/books**; for this exercise one prefix is enough."*

### C. Inject the service (constructor)

| You type | Say this |
|----------|----------|
| `private final BookService bookService;` | *"The controller depends on **BookService** — I keep it **final** so the collaboration is fixed after construction."* |
| `public BookController(BookService bookService) { this.bookService = bookService; }` | *"Spring **constructor injection** — I don't need **@Autowired** on the constructor in recent Spring Boot if there's a single constructor. This makes unit tests easy: I pass a mock service."* |

**If you forgot the service first:**

- *"I'll define **BookService** next; the controller shouldn't compile until the collaboration exists — that's intentional."*

### D. Add a handler method (template for every endpoint)

Before typing the method:

- *"Next endpoint: **\{GET/POST/…\}** **\{path\}** — success **\{200/201/204\}**, body **\{yes/no\}**."*

| Piece | Say this |
|-------|----------|
| `public List<Book> getAll()` or `ResponseEntity<...>` | *"I return **ResponseEntity** when I care about status and headers; a plain type is fine when **200** with a body is always enough."* |
| `@GetMapping` | *"**@GetMapping** on the base path handles **GET /api/books** — safe and **idempotent**."* |
| `@GetMapping("/{id}")` | *"The **\{id\}** segment is a **path variable** — part of the resource identity, not the query string."* |
| `@PathVariable Long id` | *"**@PathVariable** binds the URL segment to this parameter; Spring converts types for us."* |
| `@PostMapping` | *"**POST** creates a resource — I'll return **201 Created** with the created representation."* |
| `@RequestBody CreateBookRequest request` | *"**@RequestBody** tells Spring to deserialize JSON from the client into this Java object."* |
| `@Valid @RequestBody ...` | *"**@Valid** runs Bean Validation on the request **before** this method body runs."* |
| `@DeleteMapping("/{id}")` | *"**DELETE** removes the resource; I'll use **204 No Content** when there's no response body."* |
| Method body: `return bookService.findAll();` | *"The controller **delegates** to the service — no business logic here, only HTTP mapping."* |
| `return ResponseEntity.status(HttpStatus.CREATED).body(created);` | *"Explicit **201** documents the contract better than returning 200 after a create."* |
| `return ResponseEntity.noContent().build();` | *"**204** means success with an empty body — typical for DELETE."* |

### E. When you add logic (where it belongs)

| Situation | Say this |
|-----------|----------|
| You start writing `if` / loops in the controller | *"I'll move this to **BookService** — controllers should stay thin."* |
| In the service: `map.get(id)` | *"The service owns the **in-memory store** and rules like **find-or-throw**."* |
| `orElseThrow(() -> new BookNotFoundException(id))` | *"I'll throw a **domain exception**; the controller advice will turn that into **404** for the client."* |
| `idGenerator.incrementAndGet()` | *"ID generation is a **business/detail** concern, so it lives in the service layer."* |

### F. One full mini-script (POST create — read aloud once)

> *"I'm creating **BookController** in the web package — HTTP only.*  
> *Class level: **@RestController** and **@RequestMapping('/api/books')**.*  
> *I inject **BookService** through the constructor for testability.*  
> *For create: **@PostMapping**, **@Valid** on the request body, call **service.create**, return **ResponseEntity** with **201** and the created book in the body.*  
> *Validation and 'book not found' stay out of this class."*

---

### 3. After coding (1–2 minutes)

- *"I'll start the app and hit the endpoint with **curl** or the IDE HTTP client."*
- *"Happy path: … Edge case I considered: …"*
- *"If we had more time, I'd add **tests with MockMvc**, persistence, and pagination."*

---

## Ticket backlog (small → harder)

Do **one ticket per practice session**. Narrate the whole time.

### Ticket 0 — Warm-up (5 min)

**Goal:** Run the empty app and say the architecture plan aloud.

- Run `./mvnw spring-boot:run`.
- Say: layers you will create, REST conventions, what you will *not* do yet (auth, DB).

**Done when:** App starts; you explained the plan without reading notes.

---

### Ticket 1 — List & create books (core REST)

**User story:** As a client, I want to manage books in memory.

**API:**

| Method | Path | Body | Success |
|--------|------|------|---------|
| `GET` | `/api/books` | — | `200` + JSON array |
| `GET` | `/api/books/{id}` | — | `200` or `404` |
| `POST` | `/api/books` | `{ "title", "author", "isbn" }` | `201` + created book |
| `DELETE` | `/api/books/{id}` | — | `204` or `404` |

**Model hints:**

- `Book`: `Long id`, `String title`, `String author`, `String isbn`
- Store: `Map<Long, Book>` in the service; generate ids with `AtomicLong`

**Say while building:**

- *"POST returns **201 Created**; I can add a **Location** header later."*
- *"GET by id returns **404** when missing — I'll handle that in Ticket 2 cleanly."*

---

### Ticket 2 — Validation + error responses

**User story:** Reject bad input and return consistent JSON errors.

**Rules:**

- `title` and `author`: not blank
- `isbn`: exactly 13 characters (simple rule for practice)

**Add:**

- `@Valid` on request body
- `@ControllerAdvice` + `@ExceptionHandler` for:
  - validation errors → `400` with field messages
  - not found → `404` with a simple body `{ "message": "..." }`

**Say:**

- *"Validation belongs on the **DTO/request object**, not hidden in the service."*
- *"Central exception handling keeps controllers thin and responses consistent."*

---

### Ticket 3 — Update (PUT) + idempotency

**User story:** Replace a book by id.

| Method | Path | Success |
|--------|------|---------|
| `PUT` | `/api/books/{id}` | `200` with updated book, or `404` |

**Say:**

- *"**PUT** is idempotent: calling it twice with the same payload leaves the resource in the same state."*
- *"I treat PUT as **full replacement** of the resource representation."*

---

### Ticket 4 — Query filter

**User story:** `GET /api/books?author=Orwell` returns only matching books.

**Say:**

- *"Filtering can live in the service for now; with JPA we'd push this to the query layer."*

---

### Ticket 5 — (Stretch) PATCH status field

Add optional field `read: boolean`. `PATCH /api/books/{id}/read` with `{ "read": true }`.

**Say:**

- *"PATCH is for **partial update**; PATCH is not required to be idempotent in the same way as PUT."*

---

## Questions you should practice answering (out loud)

Use the **STAR-lite** format: short definition → one sentence example from this project.

1. **What is REST?**  
   Resources identified by URLs; operations via HTTP methods; stateless communication; representations usually JSON.

2. **Difference between `@RestController` and `@Controller`?**  
   `@RestController` = `@Controller` + `@ResponseBody` on handler methods — return value goes directly to the HTTP body.

3. **Why separate Controller and Service?**  
   HTTP concerns vs business rules; easier unit tests on service without MockMvc.

4. **When do you return 200 vs 201 vs 204?**  
   200 OK with body; 201 Created after POST; 204 No Content after DELETE with no body.

5. **What is dependency injection? Why constructor injection?**  
   Spring provides collaborators; constructor makes dependencies explicit and enables immutable fields.

6. **DTO vs domain entity?**  
   DTO shapes the API contract; entity/model holds your domain data — decouple so API can evolve.

7. **How does validation work in Spring MVC?**  
   `jakarta.validation` annotations on request types; `@Valid` triggers validation before your method runs.

8. **How would you test this API?**  
   `@WebMvcTest` for controller slice with `MockMvc`; `@SpringBootTest` for full context; service unit tests with mocks.

9. **Idempotency of GET, PUT, POST, DELETE?**  
   GET/PUT/DELETE idempotent in normal design; POST typically not (creates new resources).

10. **What would you add before production?**  
    Persistence, auth, logging, metrics, OpenAPI docs, integration tests, input sanitization, rate limits.

---

## Session checklist

- [ ] Repeated requirement aloud
- [ ] Named layers before creating files
- [ ] Said HTTP method + status code for each endpoint
- [ ] Demoed with curl
- [ ] Mentioned one trade-off and one "next step"

---

## Your first homework

**Tomorrow's session: Ticket 1 only.**  
Record yourself (phone voice memo is fine). If you go silent for more than 10 seconds, say: *"I'm thinking about \{X\}…"* — interviewers prefer that over dead air.

When you finish Ticket 1, ask for **Ticket 2 review** or a mock interviewer follow-up (e.g. "add ISBN uniqueness").