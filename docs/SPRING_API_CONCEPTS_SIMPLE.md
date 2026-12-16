# Spring REST API — simple concepts (your study sheet)

Read this before `@RestControllerAdvice`. Examples use your **Product** API.

---

## 1. Layers (who does what)

```
Client (JSON)
    ↓
Controller   → HTTP only (URL, status code, call service)
    ↓
Service      → business rules + mapping DTO ↔ entity
    ↓
Repository   → database (JPA)
    ↓
Entity       → one row in PostgreSQL
```

**Say in interview:** *“Controller talks HTTP. Service owns rules. Repository talks to the DB.”*

---

## 2. Validation: `@NotNull`, `@NotBlank`, `@NotEmpty`

Used on **DTOs** (request objects), not usually on the entity for API rules.

| Annotation | Simple meaning | Example |
|------------|----------------|---------|
| **`@NotNull`** | “This field must be sent” (not `null`) | `Integer priceCents` — missing in JSON → error |
| **`@NotEmpty`** | Not null **and** not empty | `List<String> tags` must have at least one item; `String` cannot be `""` |
| **`@NotBlank`** | Real text: not null, not `""`, not only spaces | `name` cannot be `"   "` |

**String `name` for create product → use `@NotBlank`.**

**Trick:**

- `@NotEmpty` on a String allows `"   "` (spaces only).
- `@NotBlank` rejects spaces-only → better for names.

**Numbers:**

- Use **`Integer`** (object) + `@NotNull` + `@Positive` if “missing” must be 400.
- Primitive **`int`** cannot be `null` — if JSON omits the field, it becomes `0`, not a validation error.

---

## 3. Why `@Valid` on the controller?

```java
@PostMapping
public ResponseEntity<?> create(@Valid @RequestBody CreateProductRequest request) {
```

- **`@RequestBody`** = Jackson turns JSON into your Java object.
- **`@Valid`** = Spring runs Bean Validation **before** your method runs.
- Bad input → **400 Bad Request** (with message), not a crash inside the service.

**Without `@Valid`:** annotations on the DTO are **ignored**.

**Say in interview:** *“`@Valid` validates at the API boundary so invalid requests fail fast with 400.”*

---

## 4. DTO: `class` vs `record`

Both can receive/send JSON.

| | **Class** (+ Lombok) | **Record** |
|---|----------------------|------------|
| Mutable? | Yes (setters) | No (fields are final) |
| Boilerplate | `@Getter` `@Setter` or `@Data` | Compiler gives constructor + accessors |
| Good for | Entities, complex mutable types | **Request/response DTOs** |

**Your project:**

- `CreateProductRequest` → **record** (incoming data, validated once)
- `ProductResponse` → **record** (outgoing data)
- `Product` → **class** + JPA (database)

**Say in interview:** *“Records are immutable snapshots for HTTP. Entities are mutable for JPA load → edit → save.”*

---

## 5. Entity constructors: `@NoArgsConstructor` and `@AllArgsConstructor`

On **`Product`** (JPA entity):

### `@NoArgsConstructor`

- JPA / Hibernate **must** create `new Product()` with no arguments, then fill fields from the DB.
- Without it (only all-args ctor), the app can fail at runtime.

### `@AllArgsConstructor`

- Not required by JPA.
- Useful for **tests**, **seed data**, building a product in code with all fields.

**Rule:** If you use `@AllArgsConstructor`, also use **`@NoArgsConstructor`** (or JPA breaks).

---

## 6. Why map **entity ↔ DTO**?

They are **not** the same job.

| Entity `Product` | DTO `CreateProductRequest` / `ProductResponse` |
|------------------|-----------------------------------------------|
| Lives in DB | Lives in HTTP JSON |
| Has `id`, JPA annotations | Create: often **no `id`** from client |
| Can change over time (DB redesign) | API should stay stable for clients |

**Mapping** = copy fields from one type to the other in the **service** (or a small `from()` method).

**Example (you already have):**

`ProductResponse.from(Product product)` copies entity → response.

**Say in interview:** *“DTO is the public contract. Entity is persistence. I map so I can change the DB without breaking clients.”*

---

## 7. Why `@Builder` helps mapping

Building objects field by field is clearer than a long constructor:

```java
ProductResponse.from(Product product) {
    return ProductResponse.builder()
        .id(product.getId())
        .name(product.getName())
        // ...
        .build();
}
```

Same idea for **`Product.builder()...build()`** when creating an entity from `CreateProductRequest`.

**Builder does not replace mapping** — it only makes the **target object** easier to build.

---

## 8. Why not return the **entity** directly?

For learning, returning `Product` sometimes works. In interviews / production, prefer **`ProductResponse`**:

1. **Hide** DB-only fields later (internal flags, versions).
2. **Avoid JPA problems** — lazy relations, Hibernate proxies → JSON errors or huge responses.
3. **Stable API** — rename a column in DB without changing JSON names (map explicitly).
4. **Security** — client cannot POST fields you only want on the entity.

**Say in interview:** *“I return a response DTO so JSON is stable and I don’t leak persistence details.”*

---

## 9. Quick map to your files

| File | Role |
|------|------|
| `ProductController` | REST paths, `@Valid`, `ResponseEntity` |
| `CreateProductRequest` | POST body + validation |
| `UpdateProductRequest` | PUT body + validation |
| `ProductResponse` | GET/POST response shape + `from(Product)` |
| `Product` | `@Entity` for table `products` |
| `ProductService` | Rules, mapping, transactions |
| `ProductRepository` | `findAll`, `save`, etc. |

---

## 10. Next: `@RestControllerAdvice` (preview)

You will add **one global class** that handles errors:

| What happens | HTTP status | Who handles it |
|--------------|-------------|----------------|
| `@Valid` fails | 400 | Advice catches validation exception |
| Product not found | 404 | Advice catches your custom exception (or `ResponseStatusException`) |
| Unexpected error | 500 | Optional generic handler |

**Goal:** controllers stay clean — **no** big `try/catch` in every method.

---

## Phrases to practice in English (30 seconds each)

1. **Validation:** “I use `@NotBlank` on name and `@Valid` on the request so bad input returns 400 at the edge.”
2. **DTO vs entity:** “DTO defines the API; entity defines the table; I map between them in the service.”
3. **Response:** “I return `ProductResponse`, not the entity, to keep the API stable and avoid JPA serialization issues.”
4. **Entity ctor:** “JPA needs a no-args constructor; `@NoArgsConstructor` provides that.”

---

When you finish `@RestControllerAdvice`, say **“quiz me on this doc”** — we only ask questions in English, no code rewrite first.

**More topics (JPA Category, partial update, advice + logs):** [INTERVIEW_QUIZ_REMINDERS.md](INTERVIEW_QUIZ_REMINDERS.md)