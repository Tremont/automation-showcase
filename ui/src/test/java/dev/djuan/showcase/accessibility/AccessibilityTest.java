package dev.djuan.showcase.accessibility;

import dev.djuan.showcase.pages.BasePage;
import dev.djuan.showcase.pages.ContactPage;
import dev.djuan.showcase.pages.HomePage;
import dev.djuan.showcase.pages.ProfessionalExperiencePage;
import dev.djuan.showcase.pages.ProjectsPage;
import dev.djuan.showcase.pages.SiteHeader.Theme;
import dev.djuan.showcase.pages.SkillsPage;
import dev.djuan.showcase.tests.BaseTest;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Scans each page once per theme with axe-core (WCAG 2.0/2.1 A and AA plus best-practice rules)
 * and fails with one message per category: image alt, labels, landmarks, titles, empty links,
 * colour contrast and ARIA. Read-only: each scan is one page load plus one theme switch.
 */
public class AccessibilityTest extends BaseTest {

    enum Page {
        HOME("home", HomePage::new),
        EXPERIENCE("professional-experience", ProfessionalExperiencePage::new),
        SKILLS("skills", SkillsPage::new),
        PROJECTS("projects", ProjectsPage::new),
        CONTACT("contact", ContactPage::new);

        final String slug;
        final Function<WebDriver, BasePage> factory;

        Page(String slug, Function<WebDriver, BasePage> factory) {
            this.slug = slug;
            this.factory = factory;
        }
    }

    @DataProvider(name = "allPages", parallel = false)
    public Object[][] allPages() {
        return combos(Page.values());
    }

    @DataProvider(name = "smokePages")
    public Object[][] smokePages() {
        return combos(Page.HOME, Page.CONTACT);
    }

    private static Object[][] combos(Page... pages) {
        return java.util.Arrays.stream(pages)
                .flatMap(p -> java.util.stream.Stream.of(Theme.LIGHT, Theme.DARK).map(t -> new Object[] {p, t}))
                .toArray(Object[][]::new);
    }

    @Test(groups = "accessibility", dataProvider = "allPages")
    public void pageHasNoAxeViolations(Page page, Theme theme) {
        assertAccessible(page, theme);
    }

    @Test(groups = "smoke-accessibility", dataProvider = "smokePages")
    public void smokePageHasNoAxeViolations(Page page, Theme theme) {
        assertAccessible(page, theme);
    }

    /** Guards against a scanner that silently finds nothing: break the DOM locally and expect axe to notice. */
    @Test(groups = {"accessibility", "smoke-accessibility"})
    public void scannerDetectsInjectedViolations() {
        HomePage home = new HomePage(driver());
        home.open();
        ((org.openqa.selenium.JavascriptExecutor) driver())
                .executeScript("document.querySelector('main').insertAdjacentHTML('beforeend',"
                        + "'<img src=\"/none.png\"><a href=\"/x\"></a><div role=\"bogus-role\"></div>');");
        AccessibilityScanner.Scan scan = AccessibilityScanner.scan(driver(), "home-injected", "light");
        List<Category> found = scan.violations().stream().map(Violation::category).distinct().toList();
        Assert.assertTrue(found.contains(Category.IMAGE_ALT), "image-alt not detected: " + found);
        Assert.assertTrue(found.contains(Category.EMPTY_LINKS), "link-name not detected: " + found);
        Assert.assertTrue(found.contains(Category.ARIA), "aria rule not detected: " + found);
    }

    private void assertAccessible(Page page, Theme theme) {
        BasePage target = page.factory.apply(driver());
        target.open();
        // Switch theme, then reload so the scan never runs mid-transition and persistence is exercised.
        target.header().selectTheme(theme);
        driver().navigate().refresh();
        target.awaitLoaded();
        Assert.assertEquals(target.header().isDarkApplied(), theme == Theme.DARK, "theme not applied after reload");
        Assert.assertFalse(target.title().isBlank(), "page has no title");

        AccessibilityScanner.Scan scan = AccessibilityScanner.scan(driver(), page.slug, theme.name().toLowerCase());
        AccessibilityReport.record(page.slug, theme.name().toLowerCase(), scan.violations());
        if (!scan.formLabelRuleApplicable()) {
            System.out.println("Form label rule: " + page.slug + " has no labelable form controls");
        }

        Map<Category, List<Violation>> byCategory = new EnumMap<>(Category.class);
        scan.violations().forEach(v -> byCategory.computeIfAbsent(v.category(), c -> new java.util.ArrayList<>()).add(v));
        if (!byCategory.isEmpty()) {
            StringBuilder message = new StringBuilder(
                    page.slug + " [" + theme + "] has " + scan.violations().size() + " axe violation(s):");
            byCategory.forEach((category, list) -> {
                message.append("\n  ").append(category.label()).append(":");
                list.forEach(v -> message.append("\n    ").append(v.ruleId()).append(" (").append(v.impact())
                        .append(") ").append(v.selector()).append(" ").append(v.html()));
            });
            Assert.fail(message.toString());
        }
    }
}
