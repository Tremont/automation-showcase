package dev.djuan.showcase.pages;

import org.openqa.selenium.WebDriver;

public class SkillsPage extends BasePage {
    public static final String PATH = "/skills";

    public SkillsPage(WebDriver driver) {
        super(driver);
    }

    @Override
    protected String path() {
        return PATH;
    }
}
