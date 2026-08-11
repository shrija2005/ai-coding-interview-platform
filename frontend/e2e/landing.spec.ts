import { test, expect } from "@playwright/test";

test("landing page renders hero and nav links", async ({ page }) => {
  await page.goto("/");
  await expect(page.getByRole("heading", { level: 1 })).toContainText("personal AI interviewer");
  await expect(page.getByRole("link", { name: "Sign up" })).toBeVisible();
});

test("signup page shows validation errors on empty submit", async ({ page }) => {
  await page.goto("/signup");
  await page.getByRole("button", { name: "Create account" }).click();
  await expect(page.getByText("Enter your name")).toBeVisible();
});
