# ADR 0001: Repository architecture

- Status: Accepted

## Context

The repository demonstrates two test styles for reviewers: API automation with Playwright and TypeScript, and UI automation with Selenium, Java, TestNG and Maven using the Page Object Model. The UI target is the live site `https://djuan.dev`; the API target is a public mock API.

## Decision

- One repository, two independent projects: `api/` (Node, no browser) and `ui/` (Maven). Each has its own dependencies, build and CI job, so either can be run or changed without the other.
- **API target: JSONPlaceholder.** Compared briefly:
  - JSONPlaceholder: no auth, long-running, stable schema. Writes are faked (not persisted).
  - restful-booker: persists data and has token auth, but the data is shared by all users and the host can be slow or reset.
  - reqres.in and Petstore: not evaluated in depth; reqres.in is oriented to auth-style demo flows and Petstore is a shared mutable sandbox, so neither was a better fit than the options above.
    JSONPlaceholder is chosen for stability and zero setup. Persisted flows are listed as planned work in the roadmap.
- **Playwright API suite:** a thin typed client (`PostsClient`) returns raw responses; a fixture injects it; zod schemas define the contract. Tests choose what to assert.
- **Selenium suite:** page objects hold locators and actions; tests hold assertions. A `SiteHeader` component object is shared by every page. The accessibility package (`ui/src/test/java/dev/djuan/showcase/accessibility`) holds an axe-core scanner, a `Category` mapping of rule ids, and `AccessibilityReport`, which a suite listener writes to `target/accessibility`. It is kept out of the default regression suite because that suite only scans the `tests` package. A fresh browser is started per test for isolation and held in a ThreadLocal so parallel runs are safe. `DriverFactory` builds Chrome or Edge from `Config`; `Waits` wraps explicit waits.
- **Configuration:** `API_BASE_URL` for the API suite. UI settings (`baseUrl`/`UI_BASE_URL`, `browser`/`BROWSER`, `headless`/`HEADLESS`) read a system property first, then the environment variable, then the default.
- **Surefire 3.5.x** is used because it still reads the TestNG suite XML directly; 3.6 does not.
- **CI:** separate `api` and `ui` jobs, run on PRs and pushes to `develop` and `main`.

## Consequences

- The UI tests depend on the live production site. They are read-only and low volume, but a site change or outage can fail them.
- The API tests depend on a third-party public service and can fail on network issues unrelated to the code.
- Because JSONPlaceholder does not persist writes, write tests verify the response contract only.
