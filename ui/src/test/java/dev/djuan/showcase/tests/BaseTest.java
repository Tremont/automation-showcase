package dev.djuan.showcase.tests;

import dev.djuan.showcase.support.DriverFactory;
import dev.djuan.showcase.support.DriverHolder;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/** One fresh browser per test keeps tests independent (clean theme/localStorage state). */
public abstract class BaseTest {
    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void startBrowser() {
        driver = DriverFactory.create();
        DriverHolder.set(driver);
    }

    @AfterMethod(alwaysRun = true)
    public void stopBrowser() {
        if (driver != null) {
            driver.quit();
        }
        DriverHolder.clear();
    }
}
