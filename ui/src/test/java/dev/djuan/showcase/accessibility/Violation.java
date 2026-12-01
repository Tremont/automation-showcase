package dev.djuan.showcase.accessibility;

/** One failing element reported by axe for one rule on one page and theme. */
public record Violation(
        String page,
        String theme,
        String ruleId,
        String impact,
        String help,
        String helpUrl,
        Category category,
        String selector,
        String html) {

    private static final int MAX_HTML = 160;

    public static String trim(String html) {
        if (html == null) {
            return "";
        }
        String flat = html.replaceAll("\\s+", " ").trim();
        return flat.length() <= MAX_HTML ? flat : flat.substring(0, MAX_HTML) + "...";
    }
}
