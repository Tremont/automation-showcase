package dev.djuan.showcase.pages;

import org.openqa.selenium.WebDriver;

/** A content page that needs no page-specific behaviour beyond the shared base. */
public class ContentPage extends BasePage {
    private final String path;

    public ContentPage(WebDriver driver, String path) {
        super(driver);
        this.path = path;
    }

    @Override
    protected String path() {
        return path;
    }
}
