package dev.djuan.showcase.pages;

import dev.djuan.showcase.support.Config;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Shared behaviour for every page: navigation, waits and page-level semantics. */
public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Config.timeout());
    }

    /** Path relative to the base URL, for example "/contact". */
    protected abstract String path();

    /** Selector that is present once the page has rendered. */
    protected By readyLocator() {
        return By.tagName("h1");
    }

    public void open() {
        driver.get(Config.baseUrl() + path());
        wait.until(ExpectedConditions.visibilityOfElementLocated(readyLocator()));
    }

    /** Waits for navigation to this page (for example after clicking a link) to finish. */
    public void awaitLoaded() {
        wait.until(ExpectedConditions.urlToBe(Config.baseUrl() + path()));
        wait.until(ExpectedConditions.visibilityOfElementLocated(readyLocator()));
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

    public SiteHeader header() {
        return new SiteHeader(driver);
    }
}
