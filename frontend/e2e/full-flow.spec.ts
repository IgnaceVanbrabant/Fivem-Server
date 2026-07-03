import { expect, test, type Page } from "@playwright/test";

/**
 * Full-stack happy path plus authorization checks:
 *   register -> browse store -> buy -> create ticket
 *   -> staff replies -> user sees reply
 *   -> a normal user can neither open /staff/tickets nor call staff APIs.
 *
 * Requires the backend running with the `dev` profile (see playwright.config.ts).
 */

const API_BASE = process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080";
const STAFF = { username: "demo_staff", password: "DemoStaff123!" }; // dev-profile seed

const runId = Date.now().toString(36);
const citizen = {
  username: `e2e_user_${runId}`,
  email: `e2e_${runId}@example.com`,
  password: "E2eTestPassword1!",
};
const ticketSubject = `Lost vehicle ${runId}`;

async function login(page: Page, username: string, password: string) {
  await page.goto("/login");
  await page.getByLabel(/username or email/i).fill(username);
  await page.getByLabel(/^password$/i).fill(password);
  await page.getByRole("button", { name: /sign in/i }).click();
  await expect(page).toHaveURL(/\/dashboard/);
}

async function logout(page: Page) {
  await page.getByRole("button", { name: /sign out/i }).click();
  await expect(page.getByRole("link", { name: /sign in/i })).toBeVisible();
}

test.describe.serial("citizen journey", () => {
  test("registers a new account", async ({ page }) => {
    await page.goto("/register");
    await page.getByLabel(/^username$/i).fill(citizen.username);
    await page.getByLabel(/^email$/i).fill(citizen.email);
    await page.getByLabel(/^password$/i).fill(citizen.password);
    await page.getByLabel(/confirm password/i).fill(citizen.password);
    await page.getByRole("button", { name: /create account/i }).click();

    await expect(page).toHaveURL(/\/dashboard/);
    await expect(page.getByTestId("header-username")).toHaveText(citizen.username);
  });

  test("browses the store and completes a (mock) purchase", async ({ page }) => {
    await login(page, citizen.username, citizen.password);

    await page.goto("/store");
    await expect(page.getByRole("heading", { name: "Store" })).toBeVisible();

    // Category navigation
    await page.getByRole("link", { name: "Vehicles" }).first().click();
    await expect(page).toHaveURL(/\/store\/vehicles/);

    // Item detail
    await page.getByTestId("item-price").first().click();
    await expect(page).toHaveURL(/\/store\/item\/\d+/);

    // Mock checkout
    await page.getByTestId("buy-button").click();
    await expect(page.getByTestId("purchase-success")).toBeVisible();

    // Order shows up in the dashboard
    await page.goto("/dashboard");
    await expect(page.getByTestId("order-row").first()).toContainText("PAID");
  });

  test("creates a support ticket", async ({ page }) => {
    await login(page, citizen.username, citizen.password);

    await page.goto("/support");
    await page.getByTestId("ticket-subject").fill(ticketSubject);
    await page.getByTestId("ticket-message-input").fill("My Sultan vanished from garage slot 3.");
    await page.getByTestId("ticket-submit").click();

    await expect(page.getByTestId("ticket-row").filter({ hasText: ticketSubject })).toBeVisible();
  });

  test("a normal user cannot reach the staff area or staff APIs", async ({ page }) => {
    await login(page, citizen.username, citizen.password);

    // Client-side guard redirects away from the staff UI…
    await page.goto("/staff/tickets");
    await expect(page).toHaveURL(/\/dashboard/);

    // …and, more importantly, the API rejects direct calls server-side.
    const status = await page.evaluate(async (apiBase) => {
      const res = await fetch(`${apiBase}/api/staff/tickets`, { credentials: "include" });
      return res.status;
    }, API_BASE);
    expect(status).toBe(401); // no bearer token sent -> unauthenticated

    // Even WITH the user's own valid access token, the role gate returns 403.
    const authedStatus = await page.evaluate(async (apiBase) => {
      const refresh = await fetch(`${apiBase}/api/auth/refresh`, {
        method: "POST",
        credentials: "include",
      });
      const { accessToken } = await refresh.json();
      const res = await fetch(`${apiBase}/api/staff/tickets`, {
        headers: { Authorization: `Bearer ${accessToken}` },
      });
      return res.status;
    }, API_BASE);
    expect(authedStatus).toBe(403);
  });

  test("staff sees the ticket in the queue and replies", async ({ page }) => {
    await login(page, STAFF.username, STAFF.password);

    await page.goto("/staff/tickets");
    const row = page.getByTestId("staff-ticket-row").filter({ hasText: ticketSubject });
    await expect(row).toBeVisible();
    await expect(row).toContainText(citizen.username); // staff can see the owner

    await row.click();
    await expect(page.getByRole("heading", { name: ticketSubject })).toBeVisible();

    await page.getByTestId("reply-input").fill("We restored your Sultan — check slot 3 again.");
    await page.getByTestId("reply-send").click();

    const staffMessage = page
      .getByTestId("ticket-message")
      .filter({ hasText: "We restored your Sultan" });
    await expect(staffMessage).toBeVisible();
    // exact: true — "demo_staff" also contains the substring "Staff"
    await expect(staffMessage.getByText("Staff", { exact: true })).toBeVisible();
  });

  test("the user sees the staff reply in their own thread", async ({ page }) => {
    await login(page, citizen.username, citizen.password);

    await page.goto("/support");
    await page.getByTestId("ticket-row").filter({ hasText: ticketSubject }).click();

    await expect(page.getByTestId("ticket-title")).toHaveText(ticketSubject);
    await expect(
      page.getByTestId("ticket-message").filter({ hasText: "We restored your Sultan" }),
    ).toBeVisible();
  });

  test("session survives sign out/in cycle (refresh token rotation)", async ({ page }) => {
    await login(page, citizen.username, citizen.password);
    await logout(page);
    await login(page, citizen.username, citizen.password);
    await expect(page.getByTestId("header-username")).toHaveText(citizen.username);
  });

  test("another user cannot open someone else's ticket by editing the URL", async ({ page }) => {
    // Find the citizen's ticket URL (as its owner).
    await login(page, citizen.username, citizen.password);
    await page.goto("/support");
    await page.getByTestId("ticket-row").filter({ hasText: ticketSubject }).click();
    await expect(page.getByTestId("ticket-title")).toHaveText(ticketSubject);
    const ticketUrl = new URL(page.url()).pathname; // e.g. /support/42
    const ticketId = ticketUrl.split("/").pop();
    await logout(page);

    // A different, freshly registered user hand-types that same URL.
    const attacker = {
      username: `e2e_attacker_${runId}`,
      email: `e2e_attacker_${runId}@example.com`,
      password: "E2eTestPassword1!",
    };
    await page.goto("/register");
    await page.getByLabel(/^username$/i).fill(attacker.username);
    await page.getByLabel(/^email$/i).fill(attacker.email);
    await page.getByLabel(/^password$/i).fill(attacker.password);
    await page.getByLabel(/confirm password/i).fill(attacker.password);
    await page.getByRole("button", { name: /create account/i }).click();
    await expect(page).toHaveURL(/\/dashboard/);

    await page.goto(ticketUrl);
    // The UI must show an access error — never the other user's thread.
    await expect(page.getByText(/does not exist or you do not have access/i)).toBeVisible();
    await expect(page.getByTestId("ticket-title")).toHaveCount(0);
    await expect(page.getByText(ticketSubject)).toHaveCount(0);

    // And the API itself (with the attacker's own valid token) returns 404,
    // proving the protection is server-side, not just a hidden page.
    const status = await page.evaluate(
      async ({ apiBase, id }) => {
        const refresh = await fetch(`${apiBase}/api/auth/refresh`, {
          method: "POST",
          credentials: "include",
        });
        const { accessToken } = await refresh.json();
        const res = await fetch(`${apiBase}/api/tickets/${id}`, {
          headers: { Authorization: `Bearer ${accessToken}` },
        });
        return res.status;
      },
      { apiBase: API_BASE, id: ticketId },
    );
    expect(status).toBe(404);
  });
});
