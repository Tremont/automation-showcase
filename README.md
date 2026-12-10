# Automation Showcase

A small demonstration of test automation practices:

- **API tests:** Playwright and TypeScript against [JSONPlaceholder](https://jsonplaceholder.typicode.com).
- **UI tests:** Selenium, Java, TestNG and Maven against [djuan.dev](https://djuan.dev), using the Page Object Model.
- **CI:** GitHub Actions, with separate API and UI jobs.

It is a portfolio demonstration, not a production test framework. Part of the [Quality Engineering Portfolio](https://github.com/Tremont/quality-engineering-portfolio); profile: [github.com/Tremont](https://github.com/Tremont).

## Tech stack

| Area      | Tools                                                  |
| --------- | ------------------------------------------------------ |
| API tests | Playwright Test, TypeScript (strict), zod              |
| UI tests  | Selenium WebDriver 4, Java 21, TestNG, Maven, Chrome, Edge, axe-core (accessibility) |
| CI        | GitHub Actions (GitHub-hosted runners, dependency cache) |

## Structure

```
api/                         Playwright + TypeScript project
  src/clients/               typed API client
  src/schemas/               zod contract schemas
  src/fixtures.ts            Playwright fixture that injects the client
  tests/                     API specs
ui/                          Maven project
  src/main/java/.../pages/   page objects and the header component
  src/main/java/.../support/ configuration and driver factory
  src/test/java/.../tests/   TestNG tests
  src/test/resources/        testng-smoke.xml, testng-regression.xml, testng-accessibility*.xml
  src/test/java/.../accessibility/  axe-core scanner, report and tests
cypress/                     independent Cypress + TypeScript smoke suite (see docs/cypress-framework.md)
docs/                        architecture decision, roadmap, framework docs
.github/workflows/ci.yml     CI
```

## Run locally

### API suite

Requires Node 22.

```bash
cd api
npm ci
npm test            # Playwright API tests; HTML report in playwright-report/
npm run typecheck
```

Set `API_BASE_URL` to target a different JSONPlaceholder-compatible host.

### UI suite

Requires JDK 21, Maven 3.9+ and Google Chrome or Microsoft Edge. Selenium Manager downloads a matching driver automatically.

```bash
cd ui
mvn test                                                      # regression suite (default), Chrome
mvn test -DsuiteXmlFile=src/test/resources/testng-smoke.xml   # smoke suite only
mvn test -Dbrowser=edge                                       # run in Edge
```

Reports are written to `target/surefire-reports` and failure screenshots to `target/screenshots`.

Settings are read from a system property first, then an environment variable, then the default:

| Setting  | Property   | Environment variable | Default                                                      |
| -------- | ---------- | -------------------- | ------------------------------------------------------------ |
| Site URL | `baseUrl`  | `UI_BASE_URL`        | `https://djuan.dev`                                          |
| Browser  | `browser`  | `BROWSER`            | `chrome` (or `edge`; any other value fails with a clear error) |
| Headless | `headless` | `HEADLESS`           | `true` (set `false` to watch the browser)                  |

Suites: `smoke` is a short check that each main page loads, navigates, has the right title and shows its key content. The `regression` suite runs every test, including the smoke group. The driver is held in a ThreadLocal, and waits are explicit (no `Thread.sleep`, no implicit waits).

The UI tests are read-only and low volume (a handful of page loads per test) because the target is a real site.

## Accessibility suite

Selenium + axe-core (`axe-selenium-java`) scans of Home, Professional Experience, Skills, Projects and Contact in the light and dark themes. Run it with `mvn test "-DsuiteXmlFile=src/test/resources/testng-accessibility.xml"`. See [docs/accessibility.md](docs/accessibility.md) for what it checks and its limits. It is not part of the default regression suite.

## Cypress suite

A separate Cypress + TypeScript smoke suite (own `package.json`, run with `cd cypress && npm ci && npm test`). See [docs/cypress-framework.md](docs/cypress-framework.md) and the [Selenium / Cypress / Playwright comparison](docs/framework-comparison.md). It runs in its own workflow, `cypress.yml`.

## CI

`.github/workflows/ci.yml` runs on pull requests and pushes to `develop` and `main`:

- `api` job: Node setup with npm cache, type check, Playwright API tests, uploads `playwright-report`.
- `ui` job: a Chrome and Edge matrix. Pull requests and pushes run the smoke suite; the weekly scheduled run and manual `workflow_dispatch` runs run the full regression suite. Each browser uploads Surefire reports and failure screenshots. The schedule is optional; delete the `schedule` block if it is not wanted.
- `accessibility` job (Chrome): PRs and pushes run the `smoke-accessibility` group; the schedule and manual runs run the full accessibility suite. Reports and violation screenshots are uploaded as artifacts.

## Design decisions

See [docs/architecture.md](docs/architecture.md) for details. In short:

- **API choice:** JSONPlaceholder, for stability and no authentication. restful-booker persists data but is shared and can be reset; it is listed in the roadmap.
- **Page Object Model:** pages hold locators and actions, tests hold assertions, and `SiteHeader` is a reusable component.
- **Typed API client with schemas:** responses are validated against zod schemas, covering positive and negative cases.
- **Independent tests:** one browser per UI test.

## Limitations

- JSONPlaceholder is a mock: POST, PUT, PATCH and DELETE return realistic responses but nothing is stored, so the write tests check response contracts only.
- Both targets are public services. Network problems or an outage can fail a run without any code change.
- The UI suite tests the live site, so a content or markup change on `djuan.dev` may require updating the page objects.
- Chrome and Edge only (smoke and regression verified locally on Windows; regression verified on ubuntu-latest in both browsers via a manual run), desktop viewport only. Each UI test starts its own browser, so the suite is slow relative to its size.
- Accessibility is covered by automated axe scans only (see [docs/accessibility.md](docs/accessibility.md)); no mobile or Firefox coverage yet. See [docs/roadmap.md](docs/roadmap.md).
