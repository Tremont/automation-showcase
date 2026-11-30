package dev.djuan.showcase.support;

import java.time.Duration;

/** Test configuration read from environment variables, with safe defaults. */
public final class Config {
    private Config() {}

    /** Site under test. Override with UI_BASE_URL (no trailing slash needed). */
    public static String baseUrl() {
        String url = System.getenv().getOrDefault("UI_BASE_URL", "https://djuan.dev");
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    /** Headless unless HEADLESS=false. */
    public static boolean headless() {
        return !"false".equalsIgnoreCase(System.getenv().getOrDefault("HEADLESS", "true"));
    }

    public static Duration timeout() {
        return Duration.ofSeconds(10);
    }
}
