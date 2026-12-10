/// <reference types="cypress" />

export type Theme = "Light" | "Dark" | "System";

declare global {
  // eslint-disable-next-line @typescript-eslint/no-namespace
  namespace Cypress {
    interface Chainable {
      /** Visit a path and wait until the main landmark has rendered. */
      openPage(path: string): Chainable<void>;
      /** Click a link in the primary navigation by its visible label. */
      clickNav(label: string): Chainable<void>;
      /** Choose a theme with the header toggle and assert it is pressed. */
      selectTheme(theme: Theme): Chainable<void>;
      /** Assert that main h2 headings match the list, in order. */
      shouldHaveSections(sections: string[]): Chainable<void>;
    }
  }
}

Cypress.Commands.add("openPage", (path: string) => {
  cy.visit(path);
  cy.get("main#main-content").should("exist");
});

Cypress.Commands.add("clickNav", (label: string) => {
  cy.get("nav[aria-label='Primary'] a:visible").contains(label).click();
});

Cypress.Commands.add("selectTheme", (theme: Theme) => {
  cy.get(`button[aria-label='${theme} theme']`)
    .click()
    .should("have.attr", "aria-pressed", "true");
});

Cypress.Commands.add("shouldHaveSections", (sections: string[]) => {
  cy.get("main h2").should(($h2) => {
    expect($h2.toArray().map((el) => el.textContent?.trim())).to.deep.equal(
      sections,
    );
  });
});
