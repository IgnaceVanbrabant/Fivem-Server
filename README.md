# HorizonRP — FiveM Roleplay Server Website (Portfolio Demo)

A full-stack demo/portfolio website for a **fictional** FiveM roleplay community, built to
showcase production-grade engineering to prospective clients: a Tebex-style store, user
dashboard, support-ticket chat with staff, and role-gated staff tooling — with an emphasis on
**API authorization done right** (BOLA/BOPLA prevention).

> Everything here is a demo: the community is fictional, checkout is simulated, and no real
> payments or personal data are involved.

## Tech stack

| Layer     | Technology |
|-----------|------------|
| Frontend  | Next.js (App Router) · TypeScript · Tailwind CSS · shadcn/ui-style components · TanStack Query · Zod |
| Backend   | Java 21 · Spring Boot 3 · Spring Security 6 · Spring Data JPA (entities only) · Flyway · JJWT · Bucket4j · springdoc-openapi |
| Database  | PostgreSQL 16 — schema hand-authored in [`schema.sql`](schema.sql), applied by Flyway (no ORM auto-migration) |
| Testing   | JUnit 5 · Mockito · MockMvc · Testcontainers (real Postgres) · Jest + React Testing Library · Playwright |

## Architecture

```text
┌──────────────────┐        HTTPS (JSON)         ┌───────────────────────┐
│   Next.js app    │ ──────────────────────────▶ │   Spring Boot API     │
│  localhost:3000  │   Authorization: Bearer     │   localhost:8080      │
│                  │   (15-min access JWT,       │                       │
│  React Query     │    kept in memory only)     │  Security filter      │
│  Zod forms       │                             │  chain → controllers  │
│                  │ ◀────────────────────────── │  → services (authz)   │
│                  │   httpOnly refresh cookie   │  → repositories       │
└──────────────────┘   (SameSite=Strict,         └──────────┬────────────┘
                        rotated on every use)               │ JDBC
                                                            ▼
                                               ┌───────────────────────┐
                                               │      PostgreSQL       │
                                               │  Flyway migrations:   │
                                               │  V1 = schema.sql      │
                                               │  V2 = store seed      │
                                               └───────────────────────┘
```

- The **frontend never sees the refresh token** (httpOnly cookie scoped to `/api/auth`).
- The **access token never touches persistent storage** (in-memory only, silently refreshed).
- The **database schema is owned by `schema.sql`** — Hibernate runs with `ddl-auto: validate`
  and can never mutate the schema.

## Repository layout

```text
├── schema.sql            # canonical DB schema (copy of the Flyway V1 baseline)
├── docker-compose.yml    # one-command local stack (db + backend + frontend)
├── backend/              # Spring Boot API  → see backend/README.md
├── frontend/             # Next.js app      → see frontend/README.md
└── .github/workflows/    # CI: backend tests, frontend tests/lint/build, e2e
```

## Quick start

### Option A — Docker Compose (one command)

```bash
docker compose up --build
```

Then open <http://localhost:3000>. The backend starts with the `dev` profile, which seeds two
demo accounts:

| Account      | Password        | Role  |
|--------------|-----------------|-------|
| `demo_user`  | `DemoUser123!`  | USER  |
| `demo_staff` | `DemoStaff123!` | STAFF |

### Option B — run each piece yourself

1. Start PostgreSQL and create a database (or `docker compose up db`).
2. Backend: copy `backend/.env.example` → configure env vars → `./mvnw spring-boot:run`
   (details in [`backend/README.md`](backend/README.md)).
3. Frontend: copy `frontend/.env.example` → `.env.local` → `npm install && npm run dev`
   (details in [`frontend/README.md`](frontend/README.md)).

## Running tests

| What | Where | Command |
|------|-------|---------|
| Backend unit + controller tests | `backend/` | `./mvnw test` |
| Backend integration tests (Testcontainers, **needs Docker**) | `backend/` | `./mvnw verify` |
| Frontend unit tests (Jest + RTL) | `frontend/` | `npm test` |
| Frontend lint | `frontend/` | `npm run lint` |
| E2E (Playwright, needs db + backend running) | `frontend/` | `npm run e2e` |

CI runs all of the above on every pull request (`.github/workflows/ci.yml`), including an e2e
job that boots the full stack.

## Security design

This project treats the OWASP API Top 10 — especially **API1: Broken Object Level
Authorization (BOLA)** and **API3: Broken Object Property Level Authorization (BOPLA)** — as a
first-class requirement, not an afterthought.

### Object-level authorization (BOLA)

- **Ownership is enforced in the repository query itself.** A regular user's ticket/order
  lookups go through `findByIdAndUserId(id, authenticatedUserId)` — there is *no code path*
  that loads another user's resource for a non-staff caller. The controller never trusts an ID
  from the URL.
- **Staff access is a separate, explicit path** under `/api/staff/**`, triple-gated: route
  rules in `SecurityConfig`, `@PreAuthorize("hasAnyRole('STAFF','ADMIN')")` on every method,
  and a `requireStaff()` re-check inside the service layer (defense in depth).
- **Non-owned resources return 404, not 403**, so attackers cannot use response codes to
  enumerate which IDs exist.
- **Regression-tested**: `BolaProtectionIT` spins up a real Postgres via Testcontainers,
  registers two users, and proves user B cannot read or write user A's ticket/order by direct
  ID manipulation, and cannot reach any staff endpoint.

### Property-level authorization / mass assignment (BOPLA)

- **JPA entities are never serialized.** Every response goes through an explicit allow-list
  DTO, scoped per role: `UserPublicDto` (id + username), `UserSelfDto` (own profile),
  `UserAdminDto` (staff view). Password hashes and lockout internals never leave the API.
- **Dedicated request DTOs for every write.** The profile update request contains *only*
  `fivemId`/`discordId` — fields like `role`, `id`, `email`, `enabled` are not bindable at
  all. An integration test posts a role-escalation payload and proves it is ignored.
- **Prices come from the database**, never from the client, at checkout.

### Authentication & session hardening

- Passwords hashed with **BCrypt (strength 12)**; never stored, returned, or logged in plaintext.
- **15-minute JWT access tokens** + **rotated refresh tokens** in httpOnly, SameSite=Strict,
  path-scoped cookies. Refresh tokens are stored **SHA-256-hashed** in the DB (revocable, and
  useless if the DB leaks). **Reuse of a rotated token revokes the whole session family.**
- **Rate limiting** (Bucket4j) on login/register per client IP + **account lockout** after 5
  failed logins (15 minutes), with a constant-time/user-enumeration-safe login flow.
- **CSRF**: the API is stateless; the single cookie-based endpoint (`/api/auth/refresh`) is
  protected by SameSite=Strict, an Origin allow-list check, and CORS restricted to exactly one
  origin.

### General hardening

- **Global exception handler** returns generic error bodies — no stack traces, SQL state, or
  internal class names ever reach a client.
- **Parameterized queries only** — all data access goes through Spring Data JPA derived
  queries/JPQL with bound parameters; no string-concatenated queries anywhere.
- **CORS** allows exactly one configured frontend origin; no wildcards.
- **Security headers** on every response: CSP, `X-Content-Type-Options: nosniff`,
  `X-Frame-Options: DENY`, HSTS, `Referrer-Policy: no-referrer`.
- **All secrets via environment variables** (`.env.example` provided; real `.env` gitignored).
- **Audit logging**: staff ticket views/replies/status changes and user-list access are
  recorded in `audit_log` with actor, action, target and timestamp.
- **Server-side validation everywhere** (Jakarta Bean Validation on all request DTOs); the
  frontend's Zod validation is a UX layer only.

### Dependency scanning

CI runs `npm audit` for the frontend and an advisory OWASP dependency-check scan for the
backend (`./mvnw org.owasp:dependency-check-maven:check`). For production, make the backend
scan a required (blocking) CI step or enable GitHub Dependabot.

## Deployment notes

- Serve both apps behind TLS and set `SECURE_COOKIES=true` so refresh cookies are `Secure`.
- Point `FRONTEND_ORIGIN` at the real frontend origin (scheme + host + port, no trailing slash).
- Generate a strong `JWT_SECRET` (`openssl rand -base64 48`) per environment; rotate on
  compromise (this invalidates all access tokens immediately).
- Flyway applies migrations on startup; for zero-downtime deploys run `flyway migrate` as a
  release step instead and disable it at boot.
- The store checkout is mocked. A real Tebex integration would create the order `PENDING`,
  redirect to Tebex, and confirm via the signed webhook at `/api/webhooks/tebex`
  (HMAC-SHA256 signature verification is already implemented there).
- Rate-limit buckets are in-memory; back them with Redis when running more than one API node.
