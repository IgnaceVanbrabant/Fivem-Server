# Backend — Spring Boot API

REST API for the FiveM RP demo. Java 21, Spring Boot 3, Spring Security 6, Spring Data JPA, Flyway, JJWT, Bucket4j, springdoc-openapi.

## Local dev setup

Prerequisites: **JDK 21**, **Maven 3.9+**, a **PostgreSQL** instance, and **Docker** (only for the Testcontainers integration tests).

```bash
cd backend
cp .env.example .env            # then edit values (see below)
# export the vars (or use a tool like direnv / dotenv), e.g.:
set -a && source .env && set +a
mvn spring-boot:run
```

The API starts on <http://localhost:8080>. Swagger UI: <http://localhost:8080/swagger-ui.html> (OpenAPI JSON at `/v3/api-docs`).

### Environment variables

All configuration is injected via env vars (see `.env.example`). The important ones:

| Variable | Purpose | Notes |
|----------|---------|-------|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | PostgreSQL connection | placeholders in `application.yml` / `application-example.yml` |
| `JWT_SECRET` | HMAC signing key | **required**, ≥ 32 bytes (`openssl rand -base64 48`) |
| `CORS_ALLOWED_ORIGINS` | allowed frontend origin(s) | comma-separated, no wildcards |
| `BCRYPT_STRENGTH` | BCrypt cost | default 12 |
| `COOKIE_SECURE` | mark cookies `Secure` | set `false` only for local http |
| `SEED_DEMO_DATA` | seed demo users + catalogue | set `false` in production |
| `TEBEX_WEBHOOK_SECRET` | webhook HMAC secret | blank = demo mode (mock) |

## Database schema & migrations

The schema is **hand-authored** in the repo-root [`schema.sql`](../schema.sql) and copied verbatim to `src/main/resources/db/migration/V1__baseline.sql`, which **Flyway** applies on startup. Hibernate runs with `ddl-auto: validate` and never creates or alters tables.

To apply the schema manually against a database:

```bash
psql "$DB_URL" -f ../schema.sql
```

> If you change `schema.sql`, update the Flyway copy too (or add a new `V2__*.sql` migration). Keep JPA entities in sync — startup validation will fail on a mismatch.

## Running tests

```bash
mvn test      # unit + MockMvc slice tests (fast, no Docker)
mvn verify    # + Testcontainers integration tests (BolaRegressionIT) — needs Docker
```

- `*Test.java` → JUnit/Mockito unit tests and `@WebMvcTest` slices (surefire).
- `*IT.java` → full `@SpringBootTest` integration tests against a real Postgres via Testcontainers (failsafe). **Docker must be running.**

## API endpoint summary

| Method | Path | Auth | Notes |
|--------|------|------|-------|
| POST | `/api/auth/register` | public | rate-limited |
| POST | `/api/auth/login` | public | rate-limited, lockout on abuse |
| POST | `/api/auth/refresh` | refresh cookie | rotates token, CSRF-protected |
| POST | `/api/auth/logout` | refresh cookie | revokes token, CSRF-protected |
| GET  | `/api/auth/me` / `/api/users/me` | user | current profile |
| PUT  | `/api/users/me` | user | update non-privileged fields only |
| GET  | `/api/store/categories`, `/api/store/items`, `/api/store/items/{id}` | public | catalogue |
| POST | `/api/orders` | user | mock checkout (server-computed total) |
| GET  | `/api/orders`, `/api/orders/{id}` | user | **ownership-scoped** |
| POST/GET | `/api/tickets`, `/api/tickets/{id}`, `/api/tickets/{id}/messages` | user | **ownership-scoped** |
| GET  | `/api/staff/tickets`, `/api/staff/tickets/{id}` | STAFF/ADMIN | all tickets, audit-logged |
| POST | `/api/staff/tickets/{id}/messages` | STAFF/ADMIN | reply, audit-logged |
| PATCH | `/api/staff/tickets/{id}/status` | STAFF/ADMIN | change status, audit-logged |
| POST | `/api/webhooks/tebex` | signature | mock payment webhook (HMAC verify stubbed) |
| GET  | `/api/public/server-status` | public | mocked live player count |

See the [root README's Security Design](../README.md#security-design) for the authorization model.
