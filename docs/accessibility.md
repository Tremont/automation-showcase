# Accessibility testing

Automated accessibility checks for [djuan.dev](https://djuan.dev) using Selenium, TestNG and axe-core (`com.deque.html.axe-core:selenium`, version 4.10.1, which works with Selenium 4.54.0 here).

## What it checks

Each of Home, Professional Experience, Skills, Projects and Contact is scanned once in the light theme and once in the dark theme (the theme is switched with the site's toggle, then the page is reloaded so the scan does not run mid-transition). axe runs the rule tags `wcag2a`, `wcag2aa`, `wcag21a`, `wcag21aa` and `best-practice`. Violations are grouped into the categories below; any violation fails the test.

| Category         | axe rules                                   |
| ---------------- | ------------------------------------------- |
| Image alt text   | `image-alt`, `role-img-alt`                 |
| Form labels      | `label`, `select-name`                      |
| Landmark regions | `region`, `landmark-*`                      |
| Page title       | `document-title` (also asserted non-blank)  |
| Empty links      | `link-name`                                 |
| Colour contrast  | `color-contrast`                            |
| ARIA             | `aria-*`                                    |
| Other            | every other rule in the tags above          |

Form labels: the scanned pages have no labelable form controls, so the rule is not applicable there. The suite logs this and will start failing if a form is added without labels.

`scannerDetectsInjectedViolations` adds a broken image, an empty link and an invalid ARIA role to the page locally (nothing is sent to the site) to prove the scanner can fail. It leaves a `home-injected-light.png` screenshot in the artifacts; that is expected.

## Run locally

Requires JDK 21, Maven 3.9+ and Chrome or Edge.

```bash
cd ui
mvn test "-DsuiteXmlFile=src/test/resources/testng-accessibility.xml"         # full suite (group: accessibility)
mvn test "-DsuiteXmlFile=src/test/resources/testng-accessibility-smoke.xml"   # smoke subset (group: smoke-accessibility)
mvn test "-DsuiteXmlFile=src/test/resources/testng-accessibility.xml" -Dbrowser=edge
```

The smoke group covers Home and Contact in both themes. The default regression suite only scans the `tests` package, so accessibility tests never run in it.

## Reports

`AccessibilityReport` prints to the console and writes, under `ui/target/accessibility/`:

- `report.txt`: readable, grouped by page and rule.
- `report.json`: the same data, machine-readable.
- `screenshots/<page>-<theme>.png`: saved when a scan finds violations.

Each violation has its rule id, impact (axe severity: minor, moderate, serious, critical), category, the affected element's CSS selector and a trimmed HTML snippet. The report also contains the violation count and an impact breakdown.

## CI

The `accessibility` job in `.github/workflows/ci.yml` runs in Chrome. Pull requests and pushes run the smoke group; scheduled and manual runs run the full suite. `target/accessibility` is uploaded as the `accessibility-reports` artifact.

## Limitations

- Automated axe scans find only a portion of accessibility problems. Passing them is not a claim of WCAG conformance.
- Keyboard-only use, screen-reader behaviour, zoom and reflow, reading order, meaningful alt text and focus management still need manual testing.
- Only these five pages, two themes and one desktop viewport are scanned. No mobile viewport yet.
- Results depend on the live site and the axe-core version bundled with the dependency; either can change results without a code change here.
- If a real violation is found, the tests fail and the finding should be fixed in the site. No rule is disabled.
