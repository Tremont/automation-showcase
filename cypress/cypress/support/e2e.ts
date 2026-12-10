import "./commands";

// Known issue on the live site: React hydration error #418 is thrown on page load.
// It is tolerated here only so smoke checks can run; any other app exception still fails the test.
// Remove this once the site fixes it (see docs/cypress-framework.md).
Cypress.on("uncaught:exception", (err) =>
  err.message.includes("Minified React error #418") ? false : undefined,
);
