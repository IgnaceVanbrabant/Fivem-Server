# Frontend — Next.js app

Next.js 14 (App Router) + TypeScript + Tailwind CSS + shadcn-style UI primitives + TanStack Query + Zod.

## Local dev setup

Prerequisites: **Node 20+**. The backend should be running (see [`../backend/README.md`](../backend/README.md)).

```bash
cd frontend
cp .env.example .env.local
npm install
npm run dev
```

App runs at <http://localhost:3000>. `next.config.mjs` rewrites `/api/*` to `BACKEND_INTERNAL_URL` (default `http://localhost:8080`), so the browser talks to a same-origin `/api` and cookies work seamlessly.

### Environment variables

| Variable | Purpose |
|----------|---------|
| `NEXT_PUBLIC_API_BASE_URL` | base path the browser uses for API calls (default `/api`) |
| `BACKEND_INTERNAL_URL` | where Next.js proxies `/api/*` (the Spring Boot backend) |

## Folder structure

```
src/
├── app/                    # App Router routes
│   ├── layout.tsx          # shell (Providers, Navbar, Footer, skip link)
│   ├── page.tsx            # landing
│   ├── store/…             # store, /store/[category], /store/item/[id]
│   ├── login, register     # auth pages
│   ├── dashboard           # profile + character (mock) + orders
│   ├── support/…           # user tickets (list, thread)
│   └── staff/tickets/…     # staff-only ticket console (role-gated)
├── components/             # UI primitives (ui/) + feature components
└── lib/                    # api client, auth context, query hooks, types, utils
```

## Component conventions
- **UI primitives** live in `components/ui/` (Button, Card, Input, …) — small, styled with Tailwind + `class-variance-authority`, following shadcn/ui patterns.
- **Feature components** compose primitives and use the `lib/hooks.ts` React Query hooks for data.
- **Data fetching** goes through `lib/api.ts` (typed fetch wrapper) — never call `fetch` directly in components.
- **Auth**: the access token is kept **in memory** (see `lib/api.ts`); the refresh token is an httpOnly cookie. `lib/auth-context.tsx` restores the session on load via `/auth/refresh`.
- **Route guards** (`RequireAuth`) are a UX convenience only — the real authorization boundary is the backend.

## Testing

```bash
npm test           # Jest + React Testing Library unit tests
npm run test:e2e   # Playwright (needs the full stack running)
npm run lint       # ESLint (next/core-web-vitals)
npm run typecheck  # tsc --noEmit
```

- Unit tests co-locate under `src/components/__tests__/` (store card, login form, ticket thread).
- Playwright specs live in `e2e/`. The config's `webServer` runs `npm run start`, so build first (`npm run build`) and ensure the backend is reachable via `BACKEND_INTERNAL_URL`.

## Accessibility
Semantic HTML, labelled form controls, `alt` text on all images, a skip-to-content link, visible focus rings, and keyboard-operable store/login/ticket flows.
