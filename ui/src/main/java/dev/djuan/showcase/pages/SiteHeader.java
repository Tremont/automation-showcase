package dev.djuan.showcase.pages;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import dev.djuan.showcase.support.Config;

/** Page component: the primary navigation and theme toggle in the site header. */
public class SiteHeader {
    private static final By PRIMARY_LINKS = By.cssSelector("nav[aria-label='Primary'] a");
    private static final By CURRENT_LINK = By.cssSelector("nav[aria-label='Primary'] a[aria-current='page']");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public SiteHeader(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Config.timeout());
    }

    public List<String> navLabels() {
        return driver.findElements(PRIMARY_LINKS).stream().map(WebElement::getText).toList();
    }

    public void clickNav(String label) {
        driver.findElements(PRIMARY_LINKS).stream()
                .filter(a -> a.getText().equals(label))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No primary nav link labelled: " + label))
                .click();
    }

    public String currentNavLabel() {
        return driver.findElement(CURRENT_LINK).getText();
    }

    public void selectTheme(Theme theme) {
        driver.findElement(themeButton(theme)).click();
        wait.until(ExpectedConditions.attributeToBe(themeButton(theme), "aria-pressed", "true"));
    }

    public boolean isDarkApplied() {
        String classes = driver.findElement(By.tagName("html")).getDomAttribute("class");
        return classes != null && List.of(classes.split("\\s+")).contains("dark");
    }

    private static By themeButton(Theme theme) {
        return By.cssSelector("button[aria-label='" + theme.label + "']");
    }

    public enum Theme {
        LIGHT("Light theme"),
        DARK("Dark theme"),
        SYSTEM("System theme");

        private final String label;

        Theme(String label) {
            this.label = label;
        }
    }
}
