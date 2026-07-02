# Horizon frontend — Next.js app

The user-facing site for HorizonRP: landing page, Tebex-style store, auth, dashboard,
support-ticket chat and staff tooling. Next.js App Router · TypeScript · Tailwind CSS ·
TanStack Query · Zod.

## Local development

```bash
cp .env.example .env.local   # point NEXT_PUBLIC_API_BASE_URL at the backend
npm install
npm run dev                  # http://localhost:3000
```

The backend must be running (see [`../backend/README.md`](../backend/README.md)) for anything
beyond the static pages to work.

### Environment variables

| Variable | Purpose |
|----------|---------|
| `NEXT_PUBLIC_API_BASE_URL` | Base URL of the Spring Boot API (baked into the client bundle — never put secrets in `NEXT_PUBLIC_*`) |
| `E2E_BASE_URL` | Optional Playwright override for the frontend URL |

## Folder structure

```text
src/
├── app/                    # App Router pages
│   ├── page.tsx            # landing (hero, features, live player count)
│   ├── store/              # /store, /store/[category], /store/item/[id]
│   ├── rules/ about/       # public content pages
│   ├── login/ register/    # auth pages
│   ├── staff-application/  # demo application form
│   ├── dashboard/          # orders, mocked character, linked IDs (auth)
│   ├── support/            # tickets: list/create + [id] thread (auth)
│   └── staff/              # tickets queue, [id] thread, users (staff-gated)
├── components/
│   ├── ui/                 # shadcn-style primitives (button, card, input…)
│   ├── auth/               # login/register forms
│   ├── store/              # item card
│   ├── tickets/            # thread, reply form, status badge
│   └── require-auth.tsx    # client-side guards (UX only — real authz is server-side)
└── lib/
    ├── api.ts              # fetch client: in-memory access token, silent refresh
    ├── auth-context.tsx    # AuthProvider / useAuth
    ├── schemas.ts          # Zod form schemas (mirror server validation)
    ├── types.ts            # API DTO types
    └── utils.ts            # cn(), price/date formatting
```

## Component conventions

- Server components by default; `"use client"` only where interactivity or React Query is
  needed.
- Data fetching goes through `apiFetch` + TanStack Query — no ad-hoc `fetch` calls in
  components.
- Forms validate with Zod on submit for fast feedback, then defer to the server's response
  (its Bean Validation errors are surfaced field-by-field). The server is always the
  authority.
- Every page handles **loading** (skeletons), **error** (alerts) and **empty** states.
- Accessibility: semantic landmarks, labelled forms, `aria-invalid`/described-by on errors,
  alt text on all images, keyboard-visible focus rings.
- Auth tokens: access token in memory only; refresh token is an httpOnly cookie the JS never
  reads. Route guards (`RequireAuth`/`RequireStaff`) are purely cosmetic — the API enforces
  everything again server-side.

## Tests

### Unit (Jest + React Testing Library)

```bash
npm test            # or npm run test:watch
```

Covers the store item card, the login form (validation, success, generic error handling),
the ticket thread (incl. staff badge rendering) and the Zod schemas.

### End-to-end (Playwright)

Prerequisites: PostgreSQL running and the backend started with the `dev` profile (seeds
`demo_staff`):

```bash
# from the repo root
docker compose up -d db
(cd backend && SPRING_PROFILES_ACTIVE=dev DB_URL=jdbc:postgresql://localhost:5432/horizon \
  DB_USERNAME=horizon DB_PASSWORD=horizon-dev-only \
  JWT_SECRET=$(openssl rand -base64 48) TEBEX_WEBHOOK_SECRET=dev ./mvnw spring-boot:run)

# in another terminal
cd frontend
npx playwright install chromium
npm run e2e
```

The suite covers: register → browse store → mock purchase → create ticket → staff reply →
user sees the reply, plus authorization checks (a normal user is redirected away from
`/staff/tickets` **and** gets 401/403 from the staff API when calling it directly).
