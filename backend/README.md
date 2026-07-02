# Backend

Spring Boot REST API for the Redwood RP FiveM portfolio template.

## Stack

- Java 21, Spring Boot 3.5, Spring Security 6
- Spring Data JPA entities with SQL-first schema management
- Flyway baseline migration at `src/main/resources/db/migration/V1__schema.sql`
- PostgreSQL driver
- JJWT access tokens and hashed opaque refresh tokens
- Jakarta Bean Validation DTOs
- springdoc-openapi Swagger UI
- JUnit 5, Mockito, Spring Security Test, Testcontainers PostgreSQL

## Environment

```bash
cp .env.example .env
```

| Variable | Description |
| --- | --- |
| `DATABASE_URL` | JDBC URL, e.g. `jdbc:postgresql://localhost:5432/redwood_rp` |
| `DATABASE_USERNAME` | PostgreSQL username |
| `DATABASE_PASSWORD` | PostgreSQL password |
| `FRONTEND_ORIGIN` | Allowed CORS origin |
| `JWT_ISSUER` | JWT issuer claim |
| `JWT_SIGNING_KEY` | 64+ character random HMAC key |
| `JWT_ACCESS_TOKEN_MINUTES` | Access token lifetime, default 15 |
| `JWT_REFRESH_TOKEN_DAYS` | Refresh token lifetime |
| `COOKIE_SECURE` | `true` behind HTTPS |
| `TEBEX_WEBHOOK_SECRET` | Placeholder for real Tebex HMAC verification |

## Run

```bash
./mvnw spring-boot:run
```

Flyway runs `V1__schema.sql` automatically. Production deployments should keep `spring.jpa.hibernate.ddl-auto=none` and run only reviewed SQL migrations.

## Tests

```bash
./mvnw test
```

Testcontainers integration tests require Docker. The BOLA regression test registers two users, creates a ticket as user A, and verifies user B receives `403` when directly requesting user A's ticket ID.

## API summary

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `POST /api/auth/logout`
- `GET /api/auth/me`
- `GET /api/store/categories`
- `GET /api/store/items`
- `GET /api/store/items/{id}`
- `POST /api/orders/checkout`
- `GET /api/orders`
- `GET /api/orders/{id}`
- `POST /api/tickets`
- `GET /api/tickets`
- `GET /api/tickets/{id}`
- `POST /api/tickets/{id}/messages`
- `GET /api/staff/tickets`
- `GET /api/staff/tickets/{id}`
- `POST /api/staff/tickets/{id}/messages`
- `POST /api/webhooks/tebex`

OpenAPI docs: `http://localhost:8080/swagger-ui.html`.

## Security implementation notes

Controllers bind request DTOs and return explicit DTOs. The service layer re-checks ownership for tickets and orders. Staff actions are audited. Refresh tokens are stored as SHA-256 hashes and rotated on use.
