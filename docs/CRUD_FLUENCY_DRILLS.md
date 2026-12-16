# CRUD fluency drills (before “real” challenges)

**Opinion:** In interviews, most live tasks are **CRUD + one rule** (validation, 404, conflict). If you can type **entity → repository → service → controller** in 15–20 minutes and **explain each layer in English**, cart/orders/auth feel easy.

**Rules for every exercise:**

1. **PostgreSQL + JPA** (no in-memory `Map` in this track).
2. **Narrate** while typing ([LIVE_CODING_PLAYBOOK.md](LIVE_CODING_PLAYBOOK.md)).
3. **Timebox** — missing the time is fine; repeat the same exercise tomorrow.
4. When done: **“Review CRUD-N”** — we ask *why*, not fix code first.
5. **Do not** add cart, orders, or security until you pass **CRUD-6**.

---

## Resource: `Product` (reuse until CRUD-6)

| Field | Notes |
|-------|--------|
| `id` | `Long`, generated |
| `name` | required |
| `description` | optional |
| `priceCents` | `int`, ≥ 1 |
| `stock` | `int`, ≥ 0 |

Base URL: `/api/products`

---

## CRUD-1 — **Read** (R in CRUD)

**Time:** 20 min

**Build:**

- `Product` `@Entity`
- `ProductRepository extends JpaRepository<Product, Long>`
- `ProductService`: `findAll()`, `findById(Long id)`
- `ProductController`: `GET /api/products`, `GET /api/products/{id}` → `404` if missing

**Seed:** `CommandLineRunner` saves 3 products on startup (dev only).

**curl:**

```bash
curl -s http://localhost:8080/api/products
curl -s http://localhost:8080/api/products/1
curl -s -o /dev/null -w "%{http_code}\n" http://localhost:8080/api/products/99999
```

**Fluency check:** You explained GET, layers, and 404 without long silence.

---

## CRUD-2 — **Create** (C)

**Time:** 15 min  
**Prerequisite:** CRUD-1 done

**Add:**

- `POST /api/products`  
- Body: `name`, `description`, `priceCents`, `stock` (no `id` from client)  
- Response: **201** + created JSON  

**Say:** *“POST is not idempotent; server generates the id.”*

**curl:**

```bash
curl -s -X POST http://localhost:8080/api/products \
  -H 'Content-Type: application/json' \
  -d '{"name":"Mouse","description":"Wireless","priceCents":2500,"stock":10}'
```

---

## CRUD-3 — **Update** (U) — full replace

**Time:** 15 min

**Add:**

- `PUT /api/products/{id}` — replace all mutable fields  
- **200** + updated body, or **404**

**Say:** *“PUT is idempotent — same payload twice gives the same result.”*

**Do not** use PATCH yet.

---

## CRUD-4 — **Delete** (D)

**Time:** 10 min

**Add:**

- `DELETE /api/products/{id}` → **204** or **404**

**Say:** *“204 means success with no response body.”*

**curl:**

```bash
curl -s -o /dev/null -w "%{http_code}\n" -X DELETE http://localhost:8080/api/products/1
```

---

## CRUD-5 — **SPEED: full CRUD from blank**

**Time:** 20 min (hard cap)

**Task:** New branch or delete product classes. Rebuild **CRUD-1 through CRUD-4** from memory.

**Pass:**

- All 5 operations work via curl  
- Finished ≤ 20 min OR you know exactly which step slowed you (annotation? repository? 201?)  

**Repeat CRUD-5 daily** until you pass 3 times in a row.

---

## CRUD-6 — **CRUD + validation + DTOs**

**Time:** 25 min

**Add:**

- `CreateProductRequest` — `@NotBlank name`, `@Min(1) priceCents`, `@Min(0) stock`  
- `UpdateProductRequest` — same rules  
- POST uses `@Valid CreateProductRequest`  
- PUT uses `@Valid UpdateProductRequest`  
- Map DTO → entity in **service**

**Say:** *“Validation on the API boundary; entity reflects persistence.”*

**Optional:** `@RestControllerAdvice` for 400 validation errors (if not yet, return default 400 is OK).

---

## CRUD-7 — **Second resource (muscle memory)**

**Time:** 20 min

**New entity:** `Category` — `id`, `name` (unique in your head only; no DB unique constraint required yet).

**Full CRUD:** `/api/categories`

**Point:** Same pattern as Product, **no copy-paste without narrating**. Interviewer cares that you’re not lost on a second resource.

---

## CRUD-8 — **One business rule**

**Time:** 15 min

**On DELETE product:** if `stock > 0`, reject with **400** and message *"Product still in stock"* (or **409 Conflict** — pick one and explain why).

**Rule lives in service only.**

---

## CRUD-9 — **Interview cleanup round**

**Time:** 15 min  
**No new endpoints.**

Refactor aloud:

- Controllers only HTTP; service has all rules  
- Remove duplicated mapping code (private method in service?)  
- Consider `ResponseEntity` only where status varies  

---

## After this track

When **CRUD-5** is easy and **CRUD-6** is done, go back to [ECOMMERCE_LIVE_DRILLS.md](ECOMMERCE_LIVE_DRILLS.md) at **Drill 5 (cart)**.

---

## Progress tracker

| Exercise | Done date | Time | Repeat? |
|----------|-----------|------|---------|
| CRUD-1 Read | | | |
| CRUD-2 Create | | | |
| CRUD-3 Update | | | |
| CRUD-4 Delete | | | |
| CRUD-5 Speed | | | |
| CRUD-6 DTOs | | | |
| CRUD-7 Category | | | |
| CRUD-8 Rule | | | |
| CRUD-9 Refactor | | | |

---

## Your task **right now**

**Start CRUD-1 only.**  
Reply **“Done CRUD-1”** when finished — Q&A review in English, no code fixes first.