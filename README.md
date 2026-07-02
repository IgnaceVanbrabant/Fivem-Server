# Los Santos Roleplay — FiveM Server Demo

A full-stack **portfolio/template** website for a fictional FiveM roleplay server. It is intentionally security-focused: the primary goal is to demonstrate a correct, defense-in-depth API (BOLA/BOPLA prevention, JWT auth, least-privilege DTOs) alongside a polished, accessible frontend.

> This is a **showcase**, not a production store. Payment processing is mocked; demo accounts and a sample catalogue are seeded on startup.

---

## Tech stack

| Layer     | Technology |
|-----------|------------|
| Frontend  | Next.js 14 (App Router), TypeScript, Tailwind CSS, shadcn-style UI, TanStack Query, Zod |
| Backend   | Java 21, Spring Boot 3, Spring Security 6, Spring Data JPA, Flyway, JJWT, Bucket4j, springdoc-openapi |
| Database  | PostgreSQL (hand-authored `schema.sql`, no ORM auto-migration) |
| Testing   | JUnit 5 + Mockito + Testcontainers (backend); Jest + React Testing Library + Playwright (frontend) |
| Infra     | Docker, docker-compose, GitHub Actions CI |

---

## Architecture

```
                          ┌──────────────────────────────┐
   Browser  ── HTTPS ───▶ │  Next.js (frontend, :3000)    │
                          │  - React Query data layer     │
                          │  - Access token in memory     │
                          │  - /api/* proxied to backend  │
                          └───────────────┬──────────────┘
                                          │  REST (JSON)
                                          │  Bearer access token (15 min)
                                          │  httpOnly refresh cookie (rotated)
                          ┌───────────────▼──────────────┐
                          │  Spring Boot API (:8080)      │
                          │  Security filter chain:       │
                          │   RateLimit → CSRF → JWT auth  │
                          │  Controllers → Services        │
                          │   (service-layer ownership)    │
                          │  Repositories                  │
                          │   (ownership-scoped queries)   │
                          └───────────────┬──────────────┘
                                          │  JDBC (parameterized)
                          ┌───────────────▼──────────────┐
                          │  PostgreSQL                   │
                          │  Schema via Flyway (schema.sql)│
                          │  ddl-auto: validate (no auto)  │
                          └───────────────────────────────┘

   Mock Tebex webhook ──▶ POST /api/webhooks/tebex (HMAC verify stubbed) ──▶ marks order PAID
```

Repository layout:

```
.
├── schema.sql                 # canonical DB schema (also the Flyway baseline)
├── docker-compose.yml         # db + backend + frontend
├── .github/workflows/ci.yml   # backend tests, frontend tests, e2e
├── backend/                   # Spring Boot API  (see backend/README.md)
└── frontend/                  # Next.js app      (see frontend/README.md)
```

---

## Quick start

### Option A — Docker (one command)

```bash
docker compose up --build
```

- Frontend: <http://localhost:3000>
- API + Swagger UI: <http://localhost:8080/swagger-ui.html>
- Demo logins: `player` / `staff` / `admin` (passwords `Player#1234`, `Staff#1234`, `Admin#1234`)

### Option B — Run each side locally

1. **Database**: start PostgreSQL and create a `fivem_rp` database (or just run the `db` service: `docker compose up db`).
2. **Backend**: see [`backend/README.md`](backend/README.md). Copy `.env.example`, set `JWT_SECRET`, then `mvn spring-boot:run`.
3. **Frontend**: see [`frontend/README.md`](frontend/README.md). `npm install && npm run dev`.

---

## Running the tests

```bash
# Backend unit + slice tests (no Docker needed)
cd backend && mvn test

# Backend + Testcontainers integration tests (Docker required)
cd backend && mvn verify

# Frontend unit tests
cd frontend && npm test

# Frontend e2e (needs the full stack running; CI does this automatically)
cd frontend && npm run test:e2e
```

---

## Security Design

Security is the centrepiece of this project. The mitigations below are implemented and covered by tests.

### Authentication & sessions
- **Password hashing:** BCrypt at strength 12; plaintext passwords are never stored or logged.
- **Tokens:** short-lived (15 min) **JWT access tokens** + long-lived **opaque refresh tokens**. Refresh tokens are stored **hashed (SHA-256)** in the DB, delivered as `httpOnly` + `Secure` + `SameSite=Strict` cookies, and **rotated on every use** (reuse of a rotated token revokes the whole family).
- **Brute-force protection:** per-IP **rate limiting** (Bucket4j) on `login`/`register`/`refresh`, plus **account lockout with exponential backoff** after repeated failures.
- **CSRF:** the API is stateless (Bearer tokens) so it isn't CSRF-able; the cookie-based `refresh`/`logout` endpoints are protected by a **double-submit token** (`X-CSRF-Token` header vs `rp_csrf` cookie) on top of `SameSite=Strict`.

### Authorization — BOLA / BOPLA prevention (core ask)
- **Object-level ownership is enforced server-side at multiple layers (defense in depth):**
  1. **Repository queries are ownership-scoped** — e.g. `findByIdAndUser_Id(id, authUserId)`. A user requesting another user's `/api/tickets/{id}` or `/api/orders/{id}` physically cannot load it and receives **404** (existence is not leaked).
  2. **Service layer re-checks** ownership (e.g. `TicketService.canAccess(userId, ticketId)`).
  3. **Method security** (`@PreAuthorize`) gates staff/admin operations — not just the route/menu.
- **Staff endpoints are a separate path** (`/api/staff/**`) gated by `hasAnyRole('STAFF','ADMIN')` at both the URL and method level.
- **Least-privilege DTOs:** entities are never serialized directly. Role-specific projections (`UserPublicDTO`, `UserSelfDTO`, `UserAdminDTO`) return only the fields appropriate to the audience (**excessive data exposure** protection).
- **Mass-assignment protection:** dedicated request DTOs for every create/update. A profile update **cannot** set `role`, `id`, `enabled`, `balance`, etc. Order totals are computed server-side from the catalogue — clients never send prices.

### General hardening
- **Global exception handler** returns generic, client-safe messages — no stack traces, no SQL/driver leakage.
- **Parameterized queries only** — all data access goes through Spring Data JPA / JPQL; no string-concatenated queries.
- **CORS** is an explicit origin allow-list (no wildcards).
- **Security headers:** CSP, `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, HSTS, `Referrer-Policy`.
- **Secrets via environment variables** only — `.env.example` files provided, real `.env` gitignored.
- **Audit logging** of privileged staff/admin actions (view/reply/status-change) with actor, resource, and IP.
- **Dependency scanning** wired into CI (`mvn org.owasp:dependency-check` and `npm audit`).

### Tested
- Testcontainers **BOLA regression IT** proves a user cannot read another user's ticket/order by id, and that a `ROLE_USER` token gets `403` from staff endpoints.
- MockMvc tests assert role gating and validation error shapes.
- Service unit tests cover ownership predicates, login lockout, and server-side total computation.

---

## Deployment notes
- Set a strong `JWT_SECRET` (≥ 32 bytes) and real DB credentials via environment variables.
- Set `SEED_DEMO_DATA=false` and `COOKIE_SECURE=true` in production (serve over HTTPS).
- Front the app with TLS; HSTS is already emitted by the backend.
- Run `mvn verify` and the Playwright suite in CI (see `.github/workflows/ci.yml`).
- Point `CORS_ALLOWED_ORIGINS` at your real frontend origin.

## License
MIT — sample/demo project. Not affiliated with Rockstar Games or Tebex. Imagery via Unsplash.
