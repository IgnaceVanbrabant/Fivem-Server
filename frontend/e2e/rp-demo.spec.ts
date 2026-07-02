import { test, expect, request as playwrightRequest } from "@playwright/test";

/**
 * Full-flow e2e: register → login → browse store → create a support ticket →
 * (as staff) reply → and verify a normal user cannot reach staff pages/APIs.
 *
 * Requires the full stack running (frontend proxying /api to the backend with a
 * seeded database). See .github/workflows/ci.yml.
 */

const STAFF = { usernameOrEmail: "staff", password: "Staff#1234" };

function uniqueUser() {
  const n = Date.now();
  return {
    username: `e2e_${n}`,
    email: `e2e_${n}@example.com`,
    password: "e2ePassword123",
    displayName: `E2E ${n}`,
  };
}

test("register, browse store, create a ticket, and staff replies", async ({ page, baseURL }) => {
  const user = uniqueUser();

  // --- Register ---
  await page.goto("/register");
  await page.getByLabel("Username").fill(user.username);
  await page.getByLabel("Email").fill(user.email);
  await page.getByLabel(/display name/i).fill(user.displayName);
  await page.getByLabel("Password").fill(user.password);
  await page.getByRole("button", { name: /create account/i }).click();
  await expect(page).toHaveURL(/\/dashboard/);

  // --- Browse the store ---
  await page.goto("/store");
  await expect(page.getByRole("heading", { name: "Store", level: 1 })).toBeVisible();
  await expect(page.getByRole("link", { name: /details/i }).first()).toBeVisible();

  // --- Create a support ticket ---
  const subject = `Stuck vehicle ${Date.now()}`;
  await page.goto("/support");
  await page.getByLabel("Subject").fill(subject);
  await page.getByLabel(/how can we help/i).fill("My car is stuck under the map, please help.");
  await page.getByRole("button", { name: /submit ticket/i }).click();
  await expect(page.getByRole("link", { name: new RegExp(subject) })).toBeVisible();

  // --- A normal user cannot navigate to the staff area (redirected away) ---
  await page.goto("/staff/tickets");
  await expect(page).not.toHaveURL(/\/staff\/tickets/);

  // --- Staff replies to the ticket in a separate session ---
  const staffContext = await page.context().browser()!.newContext();
  const staffPage = await staffContext.newPage();
  await staffPage.goto("/login");
  await staffPage.getByLabel(/username or email/i).fill(STAFF.usernameOrEmail);
  await staffPage.getByLabel(/password/i).fill(STAFF.password);
  await staffPage.getByRole("button", { name: /sign in/i }).click();
  await expect(staffPage).toHaveURL(/\/dashboard/);

  await staffPage.goto("/staff/tickets");
  await staffPage.getByRole("link", { name: new RegExp(subject) }).click();
  await staffPage.getByLabel(/reply/i).fill("Thanks for reporting — teleporting you now.");
  await staffPage.getByRole("button", { name: /send message/i }).click();
  await expect(staffPage.getByText(/teleporting you now/i)).toBeVisible();
  await staffContext.close();
});

test("normal user gets 403 when calling staff API directly (BOLA)", async ({ baseURL }) => {
  const ctx = await playwrightRequest.newContext({ baseURL });
  const user = uniqueUser();

  // Register via the API to obtain an access token.
  const reg = await ctx.post("/api/auth/register", { data: user });
  expect(reg.ok()).toBeTruthy();
  const token = (await reg.json()).accessToken as string;

  // A ROLE_USER token must be rejected by the staff endpoint with 403.
  const res = await ctx.get("/api/staff/tickets", {
    headers: { Authorization: `Bearer ${token}` },
  });
  expect(res.status()).toBe(403);
  await ctx.dispose();
});
