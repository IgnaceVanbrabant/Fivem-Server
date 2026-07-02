import { expect, test } from "@playwright/test";

test("portfolio demo flow exposes store, support, and staff surfaces", async ({ page }) => {
  await page.goto("/");
  await expect(page.getByRole("heading", { name: /secure city portal/i })).toBeVisible();

  await page.getByRole("link", { name: /browse store/i }).click();
  await expect(page.getByRole("heading", { name: "Store" })).toBeVisible();
  await page.getByRole("link", { name: /view/i }).first().click();
  await expect(page.getByText(/demo checkout only/i)).toBeVisible();

  await page.goto("/register");
  await expect(page.getByRole("heading", { name: /create your account/i })).toBeVisible();

  await page.goto("/login");
  await expect(page.getByRole("heading", { name: /welcome back/i })).toBeVisible();

  await page.goto("/support");
  await expect(page.getByRole("heading", { name: /chat with staff/i })).toBeVisible();
  await expect(page.getByLabel(/reply/i)).toBeVisible();

  await page.goto("/staff/tickets");
  await expect(page.getByRole("heading", { name: /staff ticket queue/i })).toBeVisible();
  await expect(page.getByText(/requires STAFF or ADMIN/i)).toBeVisible();
});
