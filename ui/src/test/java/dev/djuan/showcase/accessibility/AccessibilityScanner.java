package dev.djuan.showcase.accessibility;

import com.deque.html.axecore.results.CheckedNode;
import com.deque.html.axecore.results.Results;
import com.deque.html.axecore.results.Rule;
import com.deque.html.axecore.selenium.AxeBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/** Runs axe-core against the current page and converts the result into {@link Violation}s. */
public final class AccessibilityScanner {
    /** WCAG 2.0 and 2.1 level A and AA rules, plus axe best-practice rules (landmarks, region, and similar). */
    public static final List<String> TAGS = List.of("wcag2a", "wcag2aa", "wcag21a", "wcag21aa", "best-practice");

    public static final Path SCREENSHOT_DIR = Path.of("target", "accessibility", "screenshots");

    private AccessibilityScanner() {}

    public record Scan(List<Violation> violations, boolean formLabelRuleApplicable) {}

    /** Scans the loaded page. A screenshot is saved when violations are found. */
    public static Scan scan(WebDriver driver, String page, String theme) {
        Results results = new AxeBuilder().withTags(TAGS).analyze(driver);
        if (results.isErrored()) {
            throw new IllegalStateException("axe failed on " + page + ": " + results.getErrorMessage());
        }
        List<Violation> violations = new ArrayList<>();
        for (Rule rule : results.getViolations()) {
            for (CheckedNode node : rule.getNodes()) {
                violations.add(new Violation(
                        page,
                        theme,
                        rule.getId(),
                        node.getImpact() != null ? node.getImpact() : rule.getImpact(),
                        rule.getHelp(),
                        rule.getHelpUrl(),
                        Category.of(rule.getId()),
                        String.valueOf(node.getTarget()),
                        Violation.trim(node.getHtml())));
            }
        }
        if (!violations.isEmpty()) {
            screenshot(driver, page + "-" + theme);
        }
        boolean labelApplicable = results.getInapplicable().stream().noneMatch(r -> r.getId().equals("label"));
        return new Scan(violations, labelApplicable);
    }

    private static void screenshot(WebDriver driver, String name) {
        if (!(driver instanceof TakesScreenshot shooter)) {
            return;
        }
        try {
            Files.createDirectories(SCREENSHOT_DIR);
            Files.write(SCREENSHOT_DIR.resolve(name + ".png"), shooter.getScreenshotAs(OutputType.BYTES));
        } catch (IOException e) {
            System.err.println("Could not save accessibility screenshot: " + e.getMessage());
        }
    }
}
