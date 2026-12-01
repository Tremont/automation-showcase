package dev.djuan.showcase.pages;

import org.openqa.selenium.WebDriver;

public class ProfessionalExperiencePage extends BasePage {
    public static final String PATH = "/professional-experience";

    public ProfessionalExperiencePage(WebDriver driver) {
        super(driver);
    }

    @Override
    protected String path() {
        return PATH;
    }
}
