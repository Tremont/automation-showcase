import "./commands";

// React hydration error #418 is an artifact of Cypress injecting its own script into <head>,
// which changes the head React expects. It does not occur in a plain browser, so it is not a site defect.
// Only this error is ignored; any other uncaught app exception still fails the test.
Cypress.on("uncaught:exception", (err) =>
  err.message.includes("Minified React error #418") ? false : undefined,
);
