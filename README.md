# Redwood RP FiveM Portfolio Template

Redwood RP is a fictional FiveM roleplay server website built as a client-ready full-stack demo. It includes a Next.js storefront and support portal, a Spring Boot REST API, a hand-authored PostgreSQL schema, auth/session security, and tests that emphasize object-level authorization.

## Architecture

```text
Browser
  |
  | Next.js App Router, React Query, Zod forms
  v
frontend/  --------------------------+
  | bearer JWT + refresh cookie       |
  v                                   |
backend/ Spring Boot REST API         |
  | Flyway V1__schema.sql             |
  v                                   |
PostgreSQL (users, roles, store, orders, tickets, audit_log)
```

## Project layout

- `frontend/` - Next.js 16+ App Router, TypeScript, Tailwind, shadcn-style UI primitives, React Query, Jest/RTL, Playwright.
- `backend/` - Java 21, Spring Boot 3.5, Spring Security 6, Spring Data JPA entities, Flyway, PostgreSQL, JJWT, springdoc-openapi, JUnit/Mockito/Testcontainers.
- `schema.sql` - canonical hand-authored PostgreSQL schema mirrored by `backend/src/main/resources/db/migration/V1__schema.sql`.
- `docker-compose.yml` - local Postgres/backend/frontend stack.

## Local setup

```bash
cp frontend/.env.example frontend/.env.local
cp backend/.env.example backend/.env
docker compose up --build
```

Manual development:

```bash
# Backend
cd backend
./mvnw spring-boot:run

# Frontend
cd frontend
npm install
npm run dev
```

Swagger UI is available at `http://localhost:8080/swagger-ui.html`.

## Testing

```bash
cd backend && ./mvnw test
cd frontend && npm test
cd frontend && npm run test:e2e
```

Backend integration tests use Testcontainers and require Docker. Frontend e2e tests start the Next dev server automatically.

## Security design

This template is intentionally security-forward because portfolio/demo sites often underbuild authorization.

- **Password handling:** BCrypt strength 12, no plaintext password persistence or logging.
- **JWT session model:** 15-minute access tokens and longer-lived refresh tokens in httpOnly, SameSite=Strict cookies. Refresh tokens are opaque, rotated on use, hashed in `refresh_tokens`, and revocable.
- **Brute-force controls:** Login/register endpoints are rate limited and failed login attempts trigger temporary lockout/backoff.
- **CSRF:** Cookie-based state-changing endpoints use Spring Security CSRF tokens; auth bootstrap and Tebex webhook are explicitly excluded.
- **BOLA/BOPLA prevention:** Any endpoint accepting object IDs must verify ownership server-side. Ticket/order controller methods use `@PreAuthorize` with service checks, and repositories include owner-scoped queries such as `findWithMessagesByIdAndUserId` and `existsByIdAndUserId`.
- **Role model:** `ROLE_USER`, `ROLE_STAFF`, `ROLE_ADMIN` are stored in PostgreSQL and enforced by route security plus service-layer checks. Staff ticket access lives under `/api/staff/**`.
- **DTO allow-lists:** Controllers return DTO records, not JPA entities. User self/admin/public shapes should remain separate as the template grows.
- **Mass assignment:** Create/update endpoints bind dedicated request DTOs only; clients cannot set IDs, roles, balances, staff flags, or order status.
- **Data access:** Spring Data JPA parameterizes queries; no string-concatenated JPQL/native queries are used.
- **Hardening:** Generic exception responses avoid stack trace or SQL leakage. CORS is constrained to the configured frontend origin. Security headers include CSP, frame denial, content-type options, HSTS, and no-referrer policy.
- **Audit logging:** Staff ticket view/reply actions create `audit_log` rows.
- **Secrets:** Real JWT keys, DB credentials, and Tebex secrets belong in environment variables or a secret manager. Only `.env.example` placeholders are committed.
- **Dependency scanning:** CI includes frontend audit at high severity. Add Maven dependency scanning such as OWASP Dependency Check before production deployment.

## Store and payments

The store mimics Tebex categories: Vehicles, Businesses, Melee Weapons, and Subscriptions. Subscription perks are cosmetic/QoL only. Checkout is a mock flow that persists orders; `/api/webhooks/tebex` is the commented integration point for real signed webhook confirmation.

## Support system

Users can create tickets and view only their own messages. Staff can list, filter, view, and reply to all tickets through `/api/staff/tickets`. React Query polling is implemented on the frontend; STOMP over SockJS can be added later for real-time updates.

## Deployment notes

- Run Flyway migrations from `backend/src/main/resources/db/migration`; do not enable Hibernate production DDL generation.
- Set `COOKIE_SECURE=true` and HTTPS-only origins outside local development.
- Use a 64+ character random JWT signing key from a secret manager.
- Replace mock Tebex handling with HMAC verification and idempotent fulfillment before accepting real payments.
