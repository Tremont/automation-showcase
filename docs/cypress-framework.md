# Cypress framework

An independent Cypress + TypeScript smoke suite for https://djuan.dev. It lives in `cypress/` with its own `package.json`, `tsconfig.json` and `cypress.config.ts`, and shares no code with the Selenium (`ui/`) or Playwright (`api/`) projects.

## Structure

```
cypress/
  cypress.config.ts            baseUrl, viewport, video, screenshots, JUnit reporter
  cypress/e2e/smoke.cy.ts      Home, Skills, Projects, navigation, theme toggle
  cypress/fixtures/pages.json  expected paths, titles, headings, sections, card titles
  cypress/support/commands.ts  typed custom commands
  cypress/support/e2e.ts       support entry point
```

## Run

```bash
cd cypress
npm ci
npm test                                        # headless, default browser
npx cypress run --browser chrome                # what CI uses
CYPRESS_BASE_URL=https://example.test npm test  # override the target
npm run open                                    # interactive runner
```

The base URL defaults to `https://djuan.dev` and is read from `CYPRESS_BASE_URL`. The suite is read-only and low volume.

## Design

- **Fixtures as data**: expected titles, h1/h2 headings and project card titles are in `pages.json`, so a content change is a data change.
- **Typed custom commands**: `openPage`, `clickNav`, `selectTheme` and `shouldHaveSections` are declared on `Cypress.Chainable`, so specs get autocomplete and type checking.
- **Selectors** match the Selenium and axe tests: `nav[aria-label='Primary']`, `button[aria-label='Dark theme']` with `aria-pressed`, `main#main-content`, and the `dark` class on `<html>`.
- **Waiting**: Cypress retries assertions automatically; there are no fixed sleeps.
- **Reports**: screenshots on failure, a video per spec, and JUnit XML in `cypress/results/`. CI uploads all three as the `cypress-reports` artifact.
- **Viewport** is fixed at 1280x720 because Cypress' default (1000x660) shows the mobile menu instead of the primary navigation.

## CI

`.github/workflows/cypress.yml` is separate from `ci.yml`. It runs on pull requests and pushes that touch `cypress/`, weekly, and manually, using Chrome on `ubuntu-latest`.

## React hydration error #418 (Cypress artifact)

Under Cypress the site reports React hydration error #418 on page load. This is not a site defect: Cypress injects its own script into `<head>`, which changes the head that React expects. The error does not appear in a plain Chromium browser, on the live site or a local dev server. The support file ignores only that specific error; any other uncaught application exception still fails the test.

## Why Cypress

It demonstrates a second, JavaScript-native approach to UI automation next to Selenium (Java) and Playwright (TypeScript). Its interactive runner, automatic retries and built-in screenshots and video suit fast feedback on a single web app.

## Strengths

- Interactive runner with time-travel debugging and readable command logs.
- Automatic retrying of queries and assertions.
- Screenshots and video without extra setup.
- Simple setup for TypeScript projects.

## Limitations

- Runs inside the browser, so multi-tab and multi-origin flows are constrained.
- Browser support is narrower than Selenium's; Electron is deprecated as a test browser, so use Chrome or another installed browser.
- JavaScript/TypeScript only.
- Parallel runs across machines need extra setup.
- This suite is a small smoke demonstration, not a full regression suite.
