package dev.djuan.showcase.tests;

import dev.djuan.showcase.support.DriverFactory;
import dev.djuan.showcase.support.DriverHolder;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * One fresh browser per test keeps tests independent (clean theme/localStorage state).
 * The driver lives in a ThreadLocal, so the suite is safe to run in parallel.
 */
public abstract class BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void startBrowser() {
        DriverHolder.set(DriverFactory.create());
    }

    @AfterMethod(alwaysRun = true)
    public void stopBrowser() {
        WebDriver driver = DriverHolder.get();
        if (driver != null) {
            driver.quit();
        }
        DriverHolder.clear();
    }

    protected WebDriver driver() {
        return DriverHolder.get();
    }
}
