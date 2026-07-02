# Horizon API — Spring Boot backend

REST API for the HorizonRP demo site. Java 21 · Spring Boot 3 · Spring Security 6 ·
Spring Data JPA (entities only) · Flyway · PostgreSQL.

## Local development

### Prerequisites

- Java 21 (Temurin recommended)
- Maven 3.8+
- PostgreSQL 16 (or `docker compose up db` from the repo root)
- Docker — required only for the Testcontainers integration tests

### Configuration

All configuration is injected via environment variables (see
[`application.yml`](src/main/resources/application.yml) for defaults and
[`.env.example`](.env.example) for the full list):

| Variable | Purpose |
|----------|---------|
| `DB_URL` | JDBC URL, e.g. `jdbc:postgresql://localhost:5432/horizon` |
| `DB_USERNAME` / `DB_PASSWORD` | Database credentials (placeholders by default — fill in your own) |
| `JWT_SECRET` | Base64-encoded HS256 key, ≥ 32 bytes. `openssl rand -base64 48` |
| `FRONTEND_ORIGIN` | The exact CORS-allowed frontend origin |
| `SECURE_COOKIES` | `true` behind HTTPS (adds `Secure` to the refresh cookie) |
| `TEBEX_WEBHOOK_SECRET` | HMAC secret for the (stubbed) Tebex webhook |

An `application-example.yml` is also provided if you prefer a profile file over env vars —
copy it to `application-local.yml` (gitignored).

### Run

```bash
export $(grep -v '^#' .env | xargs)   # or set the variables another way
./mvnw spring-boot:run
```

With the `dev` profile (`SPRING_PROFILES_ACTIVE=dev`) two demo accounts are seeded:
`demo_user` / `DemoUser123!` and `demo_staff` / `DemoStaff123!`.

## Database & migrations

The schema is **hand-authored SQL** owned by Flyway — Hibernate is locked to
`ddl-auto: validate` and never generates DDL.

- `src/main/resources/db/migration/V1__baseline_schema.sql` — full schema (users, roles,
  refresh_tokens, store, orders, support tickets, audit_log). A copy lives at the repo root
  as [`schema.sql`](../schema.sql) for easy review; keep the two in sync when editing
  (`cp src/main/resources/db/migration/V1__baseline_schema.sql ../schema.sql`).
- `V2__seed_store_catalog.sql` — demo store catalog.
- New changes = new `V<N>__description.sql` files. Flyway applies pending migrations at
  startup; to run them manually: `./mvnw flyway:migrate -Dflyway.url=... -Dflyway.user=...`.

## Tests

```bash
./mvnw test     # unit tests + MockMvc controller tests (no Docker needed)
./mvnw verify   # + Testcontainers integration tests (REQUIRES a running Docker daemon)
```

Integration tests (`*IT.java`, run by failsafe) start a throwaway `postgres:16-alpine`
container, apply the real Flyway migrations and exercise the real security filter chain.
`BolaProtectionIT` is the authorization regression suite: it proves users cannot read/write
each other's tickets/orders by ID manipulation, cannot reach `/api/staff/**`, and cannot
escalate their role via mass assignment.

## API documentation

With the app running:

- Swagger UI: <http://localhost:8080/swagger-ui.html>
- OpenAPI JSON: <http://localhost:8080/v3/api-docs>

### Endpoint summary

| Method & path | Access | Notes |
|---|---|---|
| `POST /api/auth/register` | public (rate-limited) | Sets refresh cookie, returns access token |
| `POST /api/auth/login` | public (rate-limited) | Lockout after 5 failures |
| `POST /api/auth/refresh` | refresh cookie | Rotates the refresh token |
| `POST /api/auth/logout` | refresh cookie | Revokes token, clears cookie |
| `GET /api/users/me` · `PUT /api/users/me` | authenticated | Self profile; only fivemId/discordId writable |
| `GET /api/store/categories` / `items` / `items/{id}` / `categories/{slug}/items` | public | Catalog |
| `POST /api/orders/checkout` | authenticated | Mock payment; server-side prices |
| `GET /api/orders` · `GET /api/orders/{id}` | authenticated | Owner-scoped (staff may view any, audited path) |
| `POST /api/tickets` · `GET /api/tickets` · `GET /api/tickets/{id}` · `POST /api/tickets/{id}/messages` | authenticated | Strictly owner-scoped queries |
| `GET /api/staff/tickets[?status=]` · `GET /api/staff/tickets/{id}` · `POST .../messages` · `PATCH .../status` | STAFF/ADMIN | Audited |
| `GET /api/staff/users` | STAFF/ADMIN | Admin projection, audited |
| `POST /api/webhooks/tebex` | HMAC signature | Stubbed processing |
| `GET /api/server/status` | public | Mocked live player count |

## Package layout

```text
city.horizonrp.api
├── config/      SecurityConfig, properties, OpenAPI, dev-profile seeder
├── domain/      JPA entities (never serialized to clients)
├── dto/         request/response records — explicit allow-lists per role
├── repository/  Spring Data repositories (ownership baked into queries)
├── security/    JwtService, JwtAuthFilter, rate limiting, principal
├── service/     business logic + ALL object-level authorization checks
└── web/         thin controllers + GlobalExceptionHandler
```
