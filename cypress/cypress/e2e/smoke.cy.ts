interface PageFixture {
  name: string;
  path: string;
  title: string;
  heading: string;
  sections: string[];
  cards?: string[];
}

// Read-only smoke checks against the live site. Expected values live in fixtures/pages.json.
describe("smoke", () => {
  let pages: PageFixture[];

  before(() => {
    cy.fixture("pages").then((data: PageFixture[]) => {
      pages = data;
    });
  });

  for (const name of ["Home", "Skills", "Projects"]) {
    it(`${name} page loads with the expected title, heading and sections`, () => {
      const page = pages.find((p) => p.name === name)!;
      cy.openPage(page.path);
      cy.title().should("eq", page.title);
      cy.get("main h1").should("have.text", page.heading);
      cy.shouldHaveSections(page.sections);
      if (page.cards) {
        cy.get("main article h3").should(($h3) => {
          expect($h3.toArray().map((el) => el.textContent?.trim())).to.deep.equal(
            page.cards,
          );
        });
      }
    });
  }

  it("navigation reaches each page and marks it current", () => {
    cy.openPage("/");
    for (const label of ["Skills", "Projects"]) {
      const page = pages.find((p) => p.name === label)!;
      cy.clickNav(label);
      cy.location("pathname").should("eq", page.path);
      cy.title().should("eq", page.title);
      cy.get("nav[aria-label='Primary'] a[aria-current='page']").should(
        "have.text",
        label,
      );
    }
  });

  it("theme toggle applies dark and light and persists across reload", () => {
    cy.openPage("/");
    cy.selectTheme("Dark");
    cy.get("html").should("have.class", "dark");
    cy.reload();
    cy.get("html").should("have.class", "dark");
    cy.selectTheme("Light");
    cy.get("html").should("not.have.class", "dark");
  });
});
