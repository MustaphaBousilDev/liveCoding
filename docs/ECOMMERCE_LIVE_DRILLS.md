# E-commerce live-coding drills (interview fluency)

**Theme:** tiny shop API — products, cart, orders.

**Persistence:** PostgreSQL + JPA is configured (`docker compose up -d`). For Drills 1–3 you can use either **in-memory `Map`** (fastest repetition) or **`Product` `@Entity` + `JpaRepository`** (closer to real interviews). Cart can stay in memory until later drills.

**Your goal:** type Spring Boot layers **fast** and **clean**, while explaining out loud. Repeating the same shapes (GET + POST → split DTO → exception handler) is intentional.

---

## How to run a drill

1. **Timebox** (see table) — unfinished is OK; note what slowed you down.
2. **Narrate** using [LIVE_CODING_PLAYBOOK.md](LIVE_CODING_PLAYBOOK.md).
3. **Verify** with `curl` or IDE HTTP client.
4. **Message your reviewer:** *"Review Drill X"* + what you implemented (or paste key classes).
5. **Reset optional:** For speed drills, delete your drill files and redo from scratch.

**Packages (reuse every drill):**

```
com.imedia.practice.domain
com.imedia.practice.dto
com.imedia.practice.service
com.imedia.practice.web
com.imedia.practice.exception
```

---

## Progression overview

| # | Drill | Time | Pattern you repeat |
|---|--------|------|---------------------|
| 1 | Products — read API | 20 min | Controller + Service + domain, GET ×2 |
| 2 | Products — create | 15 min | POST + 201 + id generation |
| 3 | Products — validation | 20 min | `@Valid` + request DTO |
| 4 | **Speed repeat** Products CRUD (no PUT) | 15 min | Same as 1–3 from blank muscle memory |
| 5 | Cart lines | 25 min | Nested resource + service call |
| 6 | Stock check on add-to-cart | 20 min | Business rule in service |
| 7 | Place order | 25 min | Aggregate cart → order, clear cart |
| 8 | `@ControllerAdvice` | 20 min | 404 + 400 JSON errors |
| 9 | **Speed repeat** Cart + order happy path | 20 min | End-to-end from memory |
| 10 | Refactor cleanup | 20 min | Thin controllers, names, optional records |

Do **one drill per session** until Drill 4 is comfortable, then two short sessions per day.

---

## Drill 1 — Products: read only

**Story:** Catalog service exposes products.

**Seed (optional):** In `ProductService`, preload 2–3 products in constructor or `@PostConstruct` so GET is not empty.

**API:**

| Method | Path | Response |
|--------|------|----------|
| `GET` | `/api/products` | `200` — list of products |
| `GET` | `/api/products/{id}` | `200` one product, or `404` if missing |

**Product fields:** `id` (Long), `name`, `description`, `priceCents` (int), `stock` (int)

**Acceptance:**

- [ ] `ProductController` → `ProductService` only (no map in controller)
- [ ] In-memory `Map<Long, Product>`
- [ ] Missing id → `404` (simple `ResponseEntity.notFound()` is fine for now)

**Say out loud:** REST read, idempotent GET, delegation to service.

---

## Drill 2 — Products: create

**Add:**

| Method | Path | Body | Response |
|--------|------|------|----------|
| `POST` | `/api/products` | `{ "name", "description", "priceCents", "stock" }` | `201` + created product (with `id`) |

**Rules:**

- Generate `id` in service (`AtomicLong`).
- **Do not** accept `id` from client on create.

**Acceptance:**

- [ ] `201` + body
- [ ] POST handler uses `@RequestBody` (validation comes in Drill 3)

---

## Drill 3 — Products: validation + request DTO

**Add class** `CreateProductRequest` in `dto` package:

| Field | Rule |
|-------|------|
| `name` | not blank |
| `priceCents` | `@Min(1)` |
| `stock` | `@Min(0)` |
| `description` | optional |

**Change POST** to use `@Valid @RequestBody CreateProductRequest`.

**Acceptance:**

- [ ] Empty name → `400` (default Spring error is OK for now)
- [ ] Controller still thin — map request → domain in **service**

---

## Drill 4 — SPEED: Products from zero (15 min)

**Delete** (or new branch) product-related classes. Rebuild **Drills 1–3** from scratch.

**Pass criteria:**

- Compiles, tests manually, finished in **≤ 15 minutes**
- You narrated at least: layers, GET vs POST, 201, `@Valid`

If you miss 15 min, **still submit for review** — fluency comes from repeats.

---

## Drill 5 — Cart: add and view

**Story:** One shared cart for practice (no login). `cartId` is always `"default"` or use a single in-memory cart.

**API:**

| Method | Path | Body | Response |
|--------|------|------|----------|
| `GET` | `/api/cart` | — | `200` — lines: productId, productName, quantity, lineTotalCents |
| `POST` | `/api/cart/items` | `{ "productId", "quantity" }` | `200` or `201` — updated cart view |

**Rules:**

- If product does not exist → `404`
- If same `productId` again → **increase quantity** (merge lines)
- `lineTotalCents = product.priceCents * quantity`

**Acceptance:**

- [ ] `CartService` uses `ProductService` (or product lookup) — not duplicate product maps
- [ ] Separate `CartController` / `CartService`

---

## Drill 6 — Business rule: stock on add-to-cart

**Extend POST `/api/cart/items`:**

- If `quantity > product.stock` → reject with **`400`** and clear message (throw exception or return `badRequest` — your choice)

**Acceptance:**

- [ ] Rule lives in **service**, not controller
- [ ] You can explain **why** 400 vs 409 (either is defensible; pick one and explain)

---

## Drill 7 — Place order

**API:**

| Method | Path | Response |
|--------|------|----------|
| `POST` | `/api/orders` | `201` — order id, list of lines, `totalCents` |

**Rules:**

- Empty cart → `400` ("cart is empty")
- On success: **decrement** `product.stock` for each line
- Clear cart after order
- Store orders in `Map<Long, Order>` with new id

**Acceptance:**

- [ ] `OrderService` orchestrates cart + products
- [ ] One method name you can defend (`placeOrder`, `checkout`)

---

## Drill 8 — Central error handling

**Add** `@RestControllerAdvice`:

| Exception / case | Status | Body shape (simple) |
|------------------|--------|---------------------|
| Product not found | `404` | `{ "message": "..." }` |
| Validation (`MethodArgumentNotValidException`) | `400` | `{ "message": "...", "errors": [...] }` |
| Cart empty / insufficient stock | `400` | `{ "message": "..." }` |

**Refactor:** Services throw small runtime exceptions; controllers have **no** try/catch.

**Acceptance:**

- [ ] All drills still work via curl
- [ ] You can explain **why** one advice class beats per-controller handling

---

## Drill 9 — SPEED: Cart → order (20 min)

From a clean cart/order package (or after quick delete):

1. `GET /api/cart`
2. `POST /api/cart/items` with stock rule
3. `POST /api/orders` with stock decrement

Assume **products already exist** (keep `ProductService` or minimal stub).

**Pass:** ≤ 20 min + narration.

---

## Drill 10 — Refactor (no new endpoints)

**Goal:** interview "cleanup" round — same behavior, better code.

Checklist (do all that apply):

- [ ] Controllers only map HTTP ↔ service calls
- [ ] Use **records** for domain/DTO if you like (explain immutability)
- [ ] Rename for clarity (`CartLineResponse` vs internal model)
- [ ] Remove duplication between cart line pricing and order line pricing (one helper in service)
- [ ] Optional: `@ResponseStatus` on exceptions instead of manual mapping in advice

**Acceptance:** `./mvnw test` still green; manual curl path still works.

---

## curl cheat sheet (practice without Postman)

```bash
# Products
curl -s http://localhost:8080/api/products | jq
curl -s http://localhost:8080/api/products/1 | jq
curl -s -X POST http://localhost:8080/api/products \
  -H 'Content-Type: application/json' \
  -d '{"name":"Keyboard","description":"Mech","priceCents":9900,"stock":5}'

# Cart
curl -s http://localhost:8080/api/cart | jq
curl -s -X POST http://localhost:8080/api/cart/items \
  -H 'Content-Type: application/json' \
  -d '{"productId":1,"quantity":2}'

# Order
curl -s -X POST http://localhost:8080/api/orders | jq
```

---

## When you ask for review, include

1. **Drill number**
2. **What you’re unsure about** (one line)
3. Paste or point to: controller + service for that drill

**Reviewer will check:** layers, HTTP codes, where logic lives, naming, and one interview follow-up question.

---

## Your assignment now

**Start Drill 1 only.** Do not skip ahead.

When done, send: *"Review Drill 1"* (+ files or summary).

Next message after that: we’ll do a short **understanding quiz** (2–3 questions) and either approve **Drill 2** or give a focused fix list.