# Roadmap

Status of the test suites. This is a small demonstration project; the list is a plan, not a coverage claim.

## Done

- API (Playwright + TypeScript): typed `PostsClient`, a fixture that injects it, and zod schemas for contract checks.
- API: positive cases (list, filter, get by id, nested comments) and negative cases (unknown id, non-numeric id, unknown route, empty filter result).
- API: write operations (POST, PUT, PATCH, DELETE) asserted against the mocked responses.
- UI (Selenium + Java + TestNG + Maven): Page Object Model with `BasePage`, `SiteHeader` component, `HomePage`, `ContactPage` and `ContentPage`.
- UI: navigation labels and current-page marking, per-page semantics (one `h1`, title, `lang`, main landmark, skip link, image alt), theme toggle with persistence, contact page GitHub link.
- CI: separate API and UI jobs on GitHub-hosted runners with dependency caching and report artifacts.

## In progress

- Nothing currently.

## Planned

- API: a second public API with persisted state (for example restful-booker) to demonstrate create-then-read flows and token auth.
- API: shared response-time and header assertions as reusable helpers.
- UI: mobile navigation (menu open/close, Escape to close) at a narrow viewport.
- UI: keyboard-only navigation checks (focus order, visible focus).
- UI: an axe-core accessibility scan.
- CI: publish the Surefire report as a readable HTML summary in the job output.
- Cross-browser runs (Firefox) in the UI job.
