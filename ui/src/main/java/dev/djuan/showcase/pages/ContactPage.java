package dev.djuan.showcase.pages;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class ContactPage extends BasePage {
    public ContactPage(WebDriver driver) {
        super(driver);
    }

    @Override
    protected String path() {
        return "/contact";
    }

    /** href values of every link inside the main content area. */
    public List<String> contentLinkHrefs() {
        return driver.findElements(By.cssSelector("main a[href]")).stream()
                .map(a -> a.getDomAttribute("href"))
                .toList();
    }
}
