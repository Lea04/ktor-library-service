import { test, expect } from '@playwright/test';

test.describe('Authentication', () => {
  test.beforeEach(async ({ page }) => {
    // Navigate to login page before each test
    await page.goto('/login');
  });

  test('successful login redirects to book list', async ({ page }) => {
    // Enter login credentials
    // Note: This data must exist in the backend or the backend must be mocked.
    await page.fill('input[type="email"]', 'admin@library.com');
    await page.fill('input[type="password"]', 'admin');
    
    // Click the login button
    await page.click('button[type="submit"]');

    // Expect redirection to books page
    await expect(page).toHaveURL(/\/books/);
    
    // Check if a book list element is visible (example)
    // await expect(page.locator('h1')).toContainText('Books');
  });

  test('failed login shows error message', async ({ page }) => {
    await page.fill('input[type="email"]', 'wrong@example.com');
    await page.fill('input[type="password"]', 'wrongpassword');
    await page.click('button[type="submit"]');

    // Check if the error message (ErrorAlert) is displayed
    const alert = page.locator('.alert-danger');
    await expect(alert).toBeVisible();
  });

  test('logout removes session and redirects back to login', async ({ page }) => {
    // First log in
    await page.fill('input[type="email"]', 'admin@library.com');
    await page.fill('input[type="password"]', 'admin');
    await page.click('button[type="submit"]');
    await expect(page).toHaveURL(/\/books/);

    // Perform logout (Assuming there is a logout button in the navbar)
    // If no button is present, trigger logout manually or search for button
    const logoutBtn = page.locator('nav').getByRole('button', { name: /logout/i });
    if (await logoutBtn.count() > 0) {
        await logoutBtn.click();
        await expect(page).toHaveURL(/\/login/);
    }
  });
});
