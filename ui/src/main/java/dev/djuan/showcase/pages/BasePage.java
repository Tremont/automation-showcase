package dev.djuan.showcase.pages;

import dev.djuan.showcase.support.Config;
import dev.djuan.showcase.support.Waits;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** Shared behaviour for every page: navigation, waits and page-level semantics. */
public abstract class BasePage {
    protected final WebDriver driver;
    protected final Waits waits;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.waits = new Waits(driver);
    }

    /** Path relative to the base URL, for example "/contact". */
    protected abstract String path();

    /** Locator that is visible once the page has rendered. */
    protected By readyLocator() {
        return By.tagName("h1");
    }

    public void open() {
        driver.get(Config.baseUrl() + path());
        waits.visible(readyLocator());
    }

    /** Waits for navigation to this page (for example after clicking a link) to finish. */
    public void awaitLoaded() {
        waits.urlIs(Config.baseUrl() + path());
        waits.visible(readyLocator());
    }

    public String heading() {
        return driver.findElement(By.tagName("h1")).getText();
    }

    public int headingCount() {
        return driver.findElements(By.tagName("h1")).size();
    }

    public String title() {
        return driver.getTitle();
    }

    public String htmlLang() {
        return driver.findElement(By.tagName("html")).getDomProperty("lang");
    }

    public boolean hasMainLandmark() {
        return !driver.findElements(By.cssSelector("main#main-content")).isEmpty();
    }

    public WebElement skipLink() {
        return driver.findElement(By.cssSelector("a[href='#main-content']"));
    }

    public List<WebElement> imagesWithoutAlt() {
        return driver.findElements(By.cssSelector("img:not([alt])"));
    }

    /** Visible text of the h2 headings inside main. */
    public List<String> sectionHeadings() {
        return textsOf(By.cssSelector("main h2"));
    }

    /** Visible text of the h3 headings inside main. */
    public List<String> subHeadings() {
        return textsOf(By.cssSelector("main h3"));
    }

    /** How many elements inside main show exactly this text (used for source labels). */
    public long labelCount(String label) {
        return textsOf(By.cssSelector("main span, main p")).stream().filter(label::equals).count();
    }

    protected List<String> textsOf(By locator) {
        return driver.findElements(locator).stream().map(WebElement::getText).toList();
    }

    public SiteHeader header() {
        return new SiteHeader(driver);
    }
}
