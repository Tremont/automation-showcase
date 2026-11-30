package dev.djuan.showcase.support;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public final class DriverFactory {
    private DriverFactory() {}

    public static WebDriver create() {
        ChromeOptions options = new ChromeOptions();
        if (Config.headless()) {
            options.addArguments("--headless=new");
        }
        // Fixed size keeps the desktop navigation visible (it is hidden below the xl breakpoint).
        options.addArguments("--window-size=1440,900", "--no-sandbox", "--disable-dev-shm-usage");
        return new ChromeDriver(options);
    }
}
