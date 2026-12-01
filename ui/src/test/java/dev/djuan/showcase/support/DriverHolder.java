package dev.djuan.showcase.support;

import org.openqa.selenium.WebDriver;

/** Holds one WebDriver per test thread so listeners can reach the active session. */
public final class DriverHolder {
    private static final ThreadLocal<WebDriver> CURRENT = new ThreadLocal<>();

    private DriverHolder() {}

    public static void set(WebDriver driver) {
        CURRENT.set(driver);
    }

    public static WebDriver get() {
        return CURRENT.get();
    }

    public static void clear() {
        CURRENT.remove();
    }
}
