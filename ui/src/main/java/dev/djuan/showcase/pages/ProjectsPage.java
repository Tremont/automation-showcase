package dev.djuan.showcase.pages;

import org.openqa.selenium.WebDriver;

public class ProjectsPage extends BasePage {
    public static final String PATH = "/projects";

    public ProjectsPage(WebDriver driver) {
        super(driver);
    }

    @Override
    protected String path() {
        return PATH;
    }

    /** Project card titles (each card renders its title as an h3). */
    public java.util.List<String> projectTitles() {
        return subHeadings();
    }
}
