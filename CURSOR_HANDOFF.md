# Cursor handoff — continue live-coding with Mustapha

**Give this file to another Cursor chat / laptop.** Clone: `git clone git@github.com:MustaphaBousilDev/liveCoding.git`

---

## Who / why

Mustapha is practicing **Spring Boot REST live coding interviews**. He types the code **himself** and **explains in English** at the same time. You are a **coach + reviewer**, not a code generator by default.

---

## Coaching rules (must follow)

1. **One small ticket at a time.** After he finishes: *“Review …”* or *“Done …”*.
2. **Do not fix his code first.** Ask questions: why this annotation, why this layer, how to optimize.
3. **English only for quizzes.** He wants fluency speaking while coding.
4. **Phrases while typing** — remind him (see `docs/LIVE_CODING_PLAYBOOK.md`): restate requirement, layers, HTTP method + status, constructor injection, curl.
5. If he asks you to **implement**, then you may write code. Otherwise give the exercise and wait.
6. Topics he asked you to **remember for later quizzes** are listed below and in `docs/INTERVIEW_QUIZ_REMINDERS.md`.

---

## Project

| Item | Value |
|------|--------|
| App | Spring Boot **4.0**, Java **17**, Maven |
| DB | PostgreSQL + JPA (`ddl-auto=update`) |
| Docker | `docker compose up -d` → host port **15432** |
| Run | `./mvnw spring-boot:run` → **8080** |
| Tests | PostgreSQL `livecoding_test`, profile `test` |

**Packages (actual, not the old README layout):**

```
com.imedia.practice
  ├── controllers
  ├── services
  ├── entities
  ├── repositories
  ├── dto.product / dto.category
  └── exceptions
```

---

## What is already built

- **Product CRUD:** GET list, GET by id, POST (201), PUT, DELETE (204)
- **DTOs:** `CreateProductRequest`, `UpdateProductRequest` (partial: `Integer` + null = keep old), `ProductResponse.from(Product)`
- **Category** entity + `@OneToMany` / Product `@ManyToOne` + `category_id`
- **Category API (partial):** GET list, GET by id (`@PathVariable`), POST (`@Valid`) — **still returns 200 on create; no PUT/DELETE**
- **Exceptions:** `ResourceNotFoundException` (404), `ResourceAlreadyExistException` (409), `GlobalExceptionHanlder` (`@RestControllerAdvice`, `ProblemDetail`)
- Generic handler logs **500** with `log.error(..., ex)`
- Lombok on entities (`@Data`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor`)
- Docs: CRUD drills, e-commerce drills, playbook, quiz reminders, security **guides only** (security **not** in `pom.xml`)

**Known issues / next cleanup:**

- `ProductService.updatePorudct` — typo in method name
- POST category returns **200** not **201**
- Category missing **PUT** and **DELETE**
- No MockMvc tests beyond `contextLoads`
- No cart/orders yet
- Entity `@Entity(name="products")` vs `@Table` naming inconsistency (Product)

---

## Next live-coding step (current assignment)

**Finish Category like Product** (one session, ~25 min, he codes + narrates):

1. Keep `@RestController` (already fixed from `@Controller`).
2. POST create → **`201 Created`**.
3. Add **PUT** `/api/categories/{id}` and **DELETE** `/api/categories/{id}` (404 via `ResourceNotFoundException`).
4. Do not serialize lazy `products` collection in JSON unless intentional.

When he says **“Review Category CRUD”**: quiz first, then small fix list.

**After that (in order):**

1. **CRUD-8** — delete product if `stock > 0` → 400 or 409 in service + advice
2. **CRUD-5** — 20 min speed rebuild Product CRUD from memory
3. **CRUD-9** — rename, mapping helpers, no new endpoints
4. Then **one of:** cart (e-commerce drills), **MockMvc** test, or Spring Security (docs already in `docs/`)

---

## Quiz bank (he asked to remember these)

Quiz in English; he should answer 20–30 seconds each.

- `@NotNull` vs `@NotBlank` vs `@NotEmpty`; why `@Valid` on controller
- DTO **record** vs **class**; why map entity ↔ DTO; why not return entity; `@Builder`
- Entity `@NoArgsConstructor` / `@AllArgsConstructor`
- Partial update: `int` vs `Integer`; null means keep old
- `@OneToMany(mappedBy)`, `orphanRemoval`, `@JoinColumn`, `@Builder.Default` on collections not on `id`/`name`
- Helpers `addProduct` / `deleteProduct` (both sides of bidirectional)
- `@Entity(name)` vs `@Table(name)`
- `ResponseEntity` vs `@ResponseBody` / `@RestController`
- Does `@RestControllerAdvice` hide logs? How to log 404/400 vs 500

Full answers: `docs/INTERVIEW_QUIZ_REMINDERS.md`.

---

## Phrases he should say while coding

- *“Let me restate the requirement…”*
- *“Controller is HTTP only; service has rules; repository talks to the DB.”*
- *“This is GET/POST/PUT/DELETE … success status is 200/201/204 because…”*
- *“Constructor injection, final field, easy to test.”*
- *“`@Valid` runs Bean Validation before the method body.”*
- *“I map DTO to entity so the API contract stays separate from JPA.”*

---

## Commands (other laptop)

```bash
git clone git@github.com:MustaphaBousilDev/liveCoding.git
cd liveCoding
docker compose up -d
./mvnw spring-boot:run
```

If port 15432 is busy, set `POSTGRES_HOST_PORT` and matching `DB_URL` (see `.env.example`).

---

## How to start a new Cursor chat on the other laptop

Paste this into the first message:

> Read `CURSOR_HANDOFF.md` and `AGENTS.md`. I am practicing Spring Boot live coding: I write the code and explain in English. Do not implement the next ticket unless I ask. Give me the next small exercise. When I say Review, quiz me first (no rewrite). Current next step: finish Category CRUD (201 + PUT + DELETE).
