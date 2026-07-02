import { defineConfig, devices } from "@playwright/test";

/**
 * E2E tests exercise the REAL stack:
 *  - PostgreSQL running (e.g. docker compose up db)
 *  - backend running with the `dev` profile (seeds demo_user/demo_staff):
 *      cd backend && SPRING_PROFILES_ACTIVE=dev mvn spring-boot:run
 *  - the frontend dev server is started automatically below.
 */
export default defineConfig({
  testDir: "./e2e",
  fullyParallel: false, // scenarios share seeded accounts; keep them ordered
  workers: 1,
  retries: process.env.CI ? 1 : 0,
  reporter: process.env.CI ? "github" : "list",
  timeout: 60_000,
  use: {
    baseURL: process.env.E2E_BASE_URL ?? "http://localhost:3000",
    trace: "on-first-retry",
  },
  projects: [{ name: "chromium", use: { ...devices["Desktop Chrome"] } }],
  webServer: {
    command: "npm run dev",
    url: "http://localhost:3000",
    reuseExistingServer: !process.env.CI,
    timeout: 120_000,
  },
});
