package dev.djuan.showcase.support;

import java.time.Duration;
import java.util.Locale;

/** Test configuration. System properties win over environment variables, then defaults apply. */
public final class Config {
    private Config() {}

    private static String read(String property, String env, String fallback) {
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) {
            value = System.getenv(env);
        }
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    /** Site under test. Override with -DbaseUrl or UI_BASE_URL (no trailing slash needed). */
    public static String baseUrl() {
        String url = read("baseUrl", "UI_BASE_URL", "https://djuan.dev");
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    /** Browser name: chrome (default) or edge. Override with -Dbrowser or BROWSER. */
    public static String browser() {
        return read("browser", "BROWSER", "chrome").toLowerCase(Locale.ROOT);
    }

    /** Headless unless -Dheadless=false or HEADLESS=false. */
    public static boolean headless() {
        return !"false".equalsIgnoreCase(read("headless", "HEADLESS", "true"));
    }

    public static Duration timeout() {
        return Duration.ofSeconds(10);
    }
}
