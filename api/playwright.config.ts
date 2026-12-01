import { defineConfig } from "@playwright/test";

// API_BASE_URL lets the suite target another JSONPlaceholder-compatible host.
const baseURL = process.env.API_BASE_URL ?? "https://jsonplaceholder.typicode.com";

export default defineConfig({
  testDir: "./tests",
  timeout: 30_000,
  retries: process.env.CI ? 2 : 0,
  workers: process.env.CI ? 2 : undefined,
  reporter: [["list"], ["html", { open: "never", outputFolder: "playwright-report" }]],
  use: {
    baseURL,
    extraHTTPHeaders: { Accept: "application/json" },
  },
});
