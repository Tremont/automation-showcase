# Framework comparison: Selenium, Cypress, Playwright

This repository contains a small example of each. The comparison reflects how the tools are designed and what was observed here; it makes no performance claims.

| | Selenium (`ui/`) | Cypress (`cypress/`) | Playwright (`api/`) |
| --- | --- | --- | --- |
| Language here | Java with TestNG | TypeScript | TypeScript |
| Other languages | Many (Java, Python, C#, JS, ...) | JavaScript/TypeScript | JS/TS, Python, Java, .NET |
| Architecture | WebDriver protocol to a browser driver | Runs in the browser alongside the app | Browser automation protocol, out of process |
| Waiting | Explicit waits written by the author (`Waits` helper) | Automatic retries of queries and assertions | Auto-waiting actions and retrying assertions |
| Debugging | IDE, logs, screenshots | Interactive runner with time travel | Trace viewer, UI mode |
| Browsers | Broad, any with a WebDriver | Chrome family, Firefox, WebKit (experimental), Electron deprecated | Chromium, Firefox, WebKit |
| Multi-tab / multi-origin | Supported | Constrained | Supported |
| Fit in the ecosystem | Long-established; common in Java/enterprise stacks | Front-end teams, quick feedback | Modern cross-browser E2E and API testing |

In this repository, Playwright is used for API tests only; the UI is covered by Selenium and Cypress.

## Use cases

- **Selenium**: existing Java suites, broad browser or language requirements, integration with grid or cloud providers.
- **Cypress**: front-end teams that want fast local feedback and a strong interactive debugging experience on a single-origin app.
- **Playwright**: new cross-browser projects, multi-tab flows, and suites that mix UI and API tests in one runner.

## Tradeoffs

- Selenium needs more setup and explicit synchronisation, but offers the widest language and browser reach.
- Cypress is pleasant to author and debug, but its in-browser model limits some scenarios and it is JS/TS only.
- Playwright covers many scenarios in one tool, but is a newer ecosystem than Selenium in many organisations.

## Selection criteria

1. Team language skills and existing tooling.
2. Required browsers and platforms.
3. Scenario needs: multiple tabs or origins, file downloads, iframes, API plus UI.
4. Debuggability and onboarding.
5. CI and reporting integration.
6. Long-term maintenance and community support.

Measure speed and flakiness on your own application before choosing; this repository does not benchmark the tools.
