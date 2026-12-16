# Live coding REST API (Spring Boot)

**GitHub:** [MustaphaBousilDev/liveCoding](https://github.com/MustaphaBousilDev/liveCoding)

Practice project for **technical interviews**: implement small tickets while **narrating in English** what you are doing and why.

**Another Cursor / laptop:** open [CURSOR_HANDOFF.md](CURSOR_HANDOFF.md) (and [AGENTS.md](AGENTS.md)) so the other AI can continue coaching without rewriting tickets by default.

## Stack

- Java **17** (your machine runs 17; you asked for 21 — install JDK 21 later and set `java.version` in `pom.xml` if needed)
- Spring Boot **4.0**
- Maven
- `spring-boot-starter-webmvc` + validation + **JPA** + **PostgreSQL**

## Database (PostgreSQL)

Start Postgres locally:

```bash
docker compose up -d
```

Connection defaults (override with env vars or copy `.env.example` → `.env`):

| Setting | Default |
|---------|---------|
| URL | `jdbc:postgresql://localhost:15432/livecoding` (Docker maps host **15432** → container 5432; change `POSTGRES_HOST_PORT` in `.env` if needed) |
| User / password | `livecoding` / `livecoding` |

Hibernate `ddl-auto=update` creates/updates tables from your `@Entity` classes.

### Databases

| Database | Used for |
|----------|----------|
| `livecoding` | App when you run `spring-boot:run` |
| `livecoding_test` | `./mvnw test` (`test` profile, `ddl-auto=create-drop`) |

The test DB is created on **first** `docker compose up` via `docker/postgres/init`. If you already had a Postgres volume before that script existed, create it once:

```bash
docker exec -it livecoding-postgres psql -U livecoding -d livecoding -c "CREATE DATABASE livecoding_test;"
```

**Tests and the app both use PostgreSQL** — start Docker before `./mvnw test`.

## Run

```bash
docker compose up -d
./mvnw spring-boot:run
```

Default port: `8080`.

### Troubleshooting

- **DB / “Unable to determine Dialect”** — Postgres is not reachable on the URL in `application.properties`. Run `docker compose up -d` and confirm: `docker port livecoding-postgres` shows `15432`. Do not use host ports `5432–5434` unless that is *your* Docker Postgres with user `livecoding`.
- **Port 8080 already in use** — stop the other process or run: `./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8082`

## Practice guide

| Doc | Use |
|-----|-----|
| **[docs/CRUD_FLUENCY_DRILLS.md](docs/CRUD_FLUENCY_DRILLS.md)** | **Start here** — CRUD repetition until fast |
| **[docs/ECOMMERCE_LIVE_DRILLS.md](docs/ECOMMERCE_LIVE_DRILLS.md)** | After CRUD track — cart, orders, etc. |
| **[docs/LIVE_CODING_PLAYBOOK.md](docs/LIVE_CODING_PLAYBOOK.md)** | English phrases + controller narration |
| **[docs/INTERVIEW_QUIZ_REMINDERS.md](docs/INTERVIEW_QUIZ_REMINDERS.md)** | All “quiz me” topics — validation, JPA, advice, logging |

**Start with Drill 1** in the e-commerce doc, then message *"Review Drill N"* when you want feedback.

**Continue on another machine:** clone this repo, then in Cursor paste the prompt at the bottom of [CURSOR_HANDOFF.md](CURSOR_HANDOFF.md).

## Suggested package layout (create as you go)

```
com.imedia.practice
  ├── web          # @RestController
  ├── service      # business logic
  ├── domain       # JPA @Entity (and records if you use DTOs)
  ├── repository   # Spring Data JpaRepository
  ├── dto          # request/response if you split them
  └── exception    # @ControllerAdvice, custom exceptions
```
