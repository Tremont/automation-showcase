import { defineConfig } from "cypress";

// The base URL can be overridden per environment, for example CYPRESS_BASE_URL=http://localhost:3000.
const baseUrl = process.env.CYPRESS_BASE_URL ?? "https://djuan.dev";

export default defineConfig({
  e2e: {
    baseUrl,
    specPattern: "cypress/e2e/**/*.cy.ts",
    supportFile: "cypress/support/e2e.ts",
    viewportWidth: 1280,
    viewportHeight: 720,
    video: true,
    screenshotOnRunFailure: true,
    defaultCommandTimeout: 8000,
    retries: { runMode: 1, openMode: 0 },
    reporter: "mocha-junit-reporter",
    reporterOptions: {
      mochaFile: "results/junit-[hash].xml",
      toConsole: false,
    },
  },
});
