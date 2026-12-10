package dev.djuan.showcase.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import dev.djuan.showcase.pages.ContentPage;
import dev.djuan.showcase.pages.HomePage;
import dev.djuan.showcase.pages.ProfessionalExperiencePage;
import dev.djuan.showcase.pages.ProjectsPage;
import dev.djuan.showcase.pages.SkillsPage;
import java.util.List;
import org.testng.annotations.Test;

/** Fast, read-only checks that the main pages load and show the content they should. */
@Test(groups = "smoke")
public class SmokeTest extends BaseTest {

    private static final String SOURCE_LABEL_INDUSTRY = "Prior industry experience";
    private static final String SOURCE_LABEL_PORTFOLIO = "Portfolio project";

    @Test(description = "Home page loads with the expected heading, title and sections")
    public void homePageLoads() {
        HomePage home = new HomePage(driver());
        home.open();
        assertEquals(home.heading(), "Djuan Ellis");
        assertEquals(home.title(), "Djuan Ellis | Quality Engineer");
        assertEquals(
                home.sectionHeadings(),
                List.of("Professional summary", "Verified career highlights", "Tools and languages"));
    }

    @Test(description = "Navigation reaches each page and each page has the right title")
    public void navigationAndTitles() {
        new HomePage(driver()).open();
        String[][] pages = {
            {"Professional Experience", "/professional-experience", "Professional Experience | Djuan Ellis"},
            {"Skills", "/skills", "Skills | Djuan Ellis"},
            {"Projects", "/projects", "Projects | Djuan Ellis"},
            {"Resume", "/resume", "Resume | Djuan Ellis"},
            {"Contact", "/contact", "Contact | Djuan Ellis"},
        };
        for (String[] page : pages) {
            new HomePage(driver()).header().clickNav(page[0]);
            ContentPage target = new ContentPage(driver(), page[1]);
            target.awaitLoaded();
            assertEquals(target.title(), page[2], "title for " + page[1]);
            assertEquals(target.header().currentNavLabel(), page[0]);
        }
    }

    @Test(description = "Professional Experience labels its content as prior industry experience")
    public void experiencePageContent() {
        ProfessionalExperiencePage page = new ProfessionalExperiencePage(driver());
        page.open();
        assertEquals(page.heading(), "Professional Experience");
        assertEquals(page.sectionHeadings(), List.of("Highlights", "What I have done", "Tools and languages"));
        assertTrue(page.subHeadings().contains("7 years of QA experience"));
        assertTrue(page.subHeadings().contains("Postman to Bruno migration"));
        assertTrue(page.labelCount(SOURCE_LABEL_INDUSTRY) > 0, "industry label missing");
        assertEquals(page.labelCount(SOURCE_LABEL_PORTFOLIO), 0, "portfolio label should not appear here");
    }

    @Test(description = "Skills page shows the five skill groups")
    public void skillsPageGroups() {
        SkillsPage page = new SkillsPage(driver());
        page.open();
        assertEquals(page.heading(), "Skills");
        assertEquals(
                page.sectionHeadings(),
                List.of(
                        "Quality Engineering and Test Practices",
                        "Automation",
                        "API Testing",
                        "CI/CD",
                        "Programming Languages",
                        "AI-Assisted Engineering"));
        assertTrue(page.labelCount(SOURCE_LABEL_INDUSTRY) > 0, "industry label missing");
    }

    @Test(description = "Projects page lists the project cards labelled as portfolio projects")
    public void projectsPageCards() {
        ProjectsPage page = new ProjectsPage(driver());
        page.open();
        assertEquals(page.heading(), "Projects");
        assertEquals(
                page.projectTitles(),
                List.of(
                        "Quality Engineering Portfolio",
                        "Playwright Automation Demonstrations",
                        "Bruno API Testing Examples",
                        "AI-Assisted Test Creation Workflow",
                        "Self-Hosted NAS Infrastructure",
                        "Cloudflare Tunnel Deployment"));
        assertTrue(page.labelCount(SOURCE_LABEL_PORTFOLIO) >= page.projectTitles().size());
        assertFalse(page.labelCount(SOURCE_LABEL_INDUSTRY) > 0, "industry label should not appear on projects");
    }
}
