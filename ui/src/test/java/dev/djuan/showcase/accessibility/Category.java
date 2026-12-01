package dev.djuan.showcase.accessibility;

import java.util.function.Predicate;

/** Groups axe rule ids into the checks the suite reports on. */
public enum Category {
    IMAGE_ALT("Image alt text", id -> id.equals("image-alt") || id.equals("role-img-alt")),
    FORM_LABELS("Form labels", id -> id.equals("label") || id.equals("select-name")),
    LANDMARKS("Landmark regions", id -> id.equals("region") || id.startsWith("landmark-")),
    PAGE_TITLE("Page title", id -> id.equals("document-title")),
    EMPTY_LINKS("Empty links", id -> id.equals("link-name")),
    COLOR_CONTRAST("Colour contrast", id -> id.equals("color-contrast")),
    ARIA("ARIA", id -> id.startsWith("aria-")),
    OTHER("Other WCAG and best-practice rules", id -> true);

    private final String label;
    private final Predicate<String> matches;

    Category(String label, Predicate<String> matches) {
        this.label = label;
        this.matches = matches;
    }

    public String label() {
        return label;
    }

    public static Category of(String ruleId) {
        for (Category category : values()) {
            if (category != OTHER && category.matches.test(ruleId)) {
                return category;
            }
        }
        return OTHER;
    }
}
