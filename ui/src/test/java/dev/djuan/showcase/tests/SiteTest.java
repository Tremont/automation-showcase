package dev.djuan.showcase.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import dev.djuan.showcase.pages.ContactPage;
import dev.djuan.showcase.pages.ContentPage;
import dev.djuan.showcase.pages.HomePage;
import dev.djuan.showcase.pages.SkillsPage;
import dev.djuan.showcase.pages.SiteHeader.Theme;
import java.util.List;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

@Test(groups = "regression")
public class SiteTest extends BaseTest {

    private static final List<String> NAV =
            List.of(
                    "Home",
                    "Professional Experience",
                    "Skills",
                    "Projects",
                    "AI Engineering",
                    "Automation Showcase",
                    "Resume",
                    "Contact");

    @DataProvider(name = "pages")
    public Object[][] pages() {
        return new Object[][] {
            {"/", "Djuan Ellis"},
            {"/professional-experience", "Professional Experience"},
            {"/skills", "Skills"},
            {"/projects", "Projects"},
            {"/resume", "Resume"},
            {"/contact", "Contact"},
        };
    }

    @Test(description = "Home page shows the name as the single h1")
    public void homeHeading() {
        HomePage home = new HomePage(driver());
        home.open();
        assertEquals(home.heading(), "Djuan Ellis");
        assertEquals(home.headingCount(), 1);
    }

    @Test(description = "Primary navigation lists every section in order")
    public void primaryNavigationLabels() {
        HomePage home = new HomePage(driver());
        home.open();
        assertEquals(home.header().navLabels(), NAV);
    }

    @Test(description = "Clicking a nav link opens the page and marks it as current")
    public void navigationMarksCurrentPage() {
        HomePage home = new HomePage(driver());
        home.open();
        home.header().clickNav("Skills");
        SkillsPage skills = new SkillsPage(driver());
        skills.awaitLoaded();
        assertEquals(skills.heading(), "Skills");
        assertEquals(skills.header().currentNavLabel(), "Skills");
        assertTrue(driver().getCurrentUrl().endsWith("/skills"));
    }

    @Test(dataProvider = "pages", description = "Each page has one h1, a title, lang and a main landmark")
    public void pageSemantics(String path, String expectedHeading) {
        ContentPage page = new ContentPage(driver(), path);
        page.open();
        assertEquals(page.heading(), expectedHeading);
        assertEquals(page.headingCount(), 1);
        assertFalse(page.title().isBlank());
        assertEquals(page.htmlLang(), "en");
        assertTrue(page.hasMainLandmark(), "main landmark missing");
        assertTrue(page.skipLink().getDomAttribute("href").equals("#main-content"));
        assertTrue(page.imagesWithoutAlt().isEmpty(), "images without alt attribute found");
    }

    @Test(description = "Theme toggle switches between dark and light and persists across reload")
    public void themeToggle() {
        HomePage home = new HomePage(driver());
        home.open();
        home.header().selectTheme(Theme.DARK);
        assertTrue(home.header().isDarkApplied());
        driver().navigate().refresh();
        home.open();
        assertTrue(home.header().isDarkApplied(), "dark theme should persist after reload");
        home.header().selectTheme(Theme.LIGHT);
        assertFalse(home.header().isDarkApplied());
    }

    @Test(description = "Contact page links to the GitHub profile")
    public void contactLinksToGitHub() {
        ContactPage contact = new ContactPage(driver());
        contact.open();
        assertTrue(
                contact.contentLinkHrefs().contains("https://github.com/Tremont"),
                "GitHub profile link missing: " + contact.contentLinkHrefs());
    }
}
