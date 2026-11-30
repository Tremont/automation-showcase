package dev.djuan.showcase.support;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

/** Creates a local WebDriver for the configured browser. Selenium Manager resolves the driver binary. */
public final class DriverFactory {
    // Fixed size keeps the desktop navigation visible (it is hidden below the xl breakpoint).
    private static final String[] COMMON_ARGS = {"--window-size=1440,900", "--no-sandbox", "--disable-dev-shm-usage"};

    private DriverFactory() {}

    public static WebDriver create() {
        return create(Config.browser(), Config.headless());
    }

    public static WebDriver create(String browser, boolean headless) {
        return switch (browser) {
            case "chrome" -> new ChromeDriver(chromeOptions(headless));
            case "edge" -> new EdgeDriver(edgeOptions(headless));
            default -> throw new IllegalArgumentException(
                    "Unsupported browser '" + browser + "'. Use 'chrome' or 'edge'.");
        };
    }

    private static ChromeOptions chromeOptions(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments(COMMON_ARGS);
        return options;
    }

    private static EdgeOptions edgeOptions(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments(COMMON_ARGS);
        return options;
    }
}
