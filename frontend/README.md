# Frontend

Next.js App Router frontend for the Redwood RP FiveM portfolio template.

## Stack

- Next.js 16+ with TypeScript
- Tailwind CSS and local shadcn-style primitives in `components/ui`
- TanStack Query for API loading, caching, loading/error/empty states
- Zod for auth form validation
- Jest + React Testing Library for unit tests
- Playwright for e2e

## Environment

```bash
cp .env.example .env.local
```

| Variable | Description |
| --- | --- |
| `NEXT_PUBLIC_API_URL` | Spring Boot API base URL, default `http://localhost:8080` |

## Scripts

```bash
npm install
npm run dev
npm run lint
npm test
npm run test:e2e
npm run build
```

## Folder conventions

- `app/` - route segments for public, auth, dashboard, support, and staff pages.
- `components/` - reusable UI and route-specific client components.
- `components/ui/` - shadcn-style primitives without generated dependency churn.
- `lib/api.ts` - typed API client with mock fallbacks for portfolio demos.
- `lib/auth.tsx` - custom JWT auth context; access token is demo-stored client-side while refresh token is backend httpOnly cookie.
- `lib/mock-data.ts` - curated stock imagery and sample entities.

## Accessibility notes

Pages use semantic headings, form labels, keyboard-focusable controls, alt text for stock imagery, and clear loading/error/empty states.
This is a [Next.js](https://nextjs.org) project bootstrapped with [`create-next-app`](https://nextjs.org/docs/app/api-reference/cli/create-next-app).

## Getting Started

First, run the development server:

```bash
npm run dev
# or
yarn dev
# or
pnpm dev
# or
bun dev
```

Open [http://localhost:3000](http://localhost:3000) with your browser to see the result.

You can start editing the page by modifying `app/page.tsx`. The page auto-updates as you edit the file.

This project uses [`next/font`](https://nextjs.org/docs/app/building-your-application/optimizing/fonts) to automatically optimize and load [Geist](https://vercel.com/font), a new font family for Vercel.

## Learn More

To learn more about Next.js, take a look at the following resources:

- [Next.js Documentation](https://nextjs.org/docs) - learn about Next.js features and API.
- [Learn Next.js](https://nextjs.org/learn) - an interactive Next.js tutorial.

You can check out [the Next.js GitHub repository](https://github.com/vercel/next.js) - your feedback and contributions are welcome!

## Deploy on Vercel

The easiest way to deploy your Next.js app is to use the [Vercel Platform](https://vercel.com/new?utm_medium=default-template&filter=next.js&utm_source=create-next-app&utm_campaign=create-next-app-readme) from the creators of Next.js.

Check out our [Next.js deployment documentation](https://nextjs.org/docs/app/building-your-application/deploying) for more details.
