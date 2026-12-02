package dev.djuan.showcase.accessibility;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * Collects scan results across tests and writes them as console output, a JSON file and a text file.
 * Violations are grouped by page and rule. Severity (impact) is axe's: minor, moderate, serious or critical.
 */
public final class AccessibilityReport {
    public static final Path DIR = Path.of("target", "accessibility");

    private static final List<ScanSummary> SCANS = new CopyOnWriteArrayList<>();

    private AccessibilityReport() {}

    public record ScanSummary(String page, String theme, List<Violation> violations) {}

    public static void record(String page, String theme, List<Violation> violations) {
        SCANS.add(new ScanSummary(page, theme, List.copyOf(violations)));
    }

    public static List<ScanSummary> scans() {
        return List.copyOf(SCANS);
    }

    public static void reset() {
        SCANS.clear();
    }

    /** Human-readable report; also what gets printed and written to report.txt. */
    public static String toText(List<ScanSummary> scans) {
        StringBuilder out = new StringBuilder("Accessibility report (axe-core)\n");
        int total = scans.stream().mapToInt(s -> s.violations().size()).sum();
        out.append("Scans: ").append(scans.size()).append(", violating elements: ").append(total).append("\n");
        out.append("Impact breakdown: ").append(impactCounts(scans)).append("\n");
        for (ScanSummary scan : scans) {
            out.append("\n== ").append(scan.page()).append(" [").append(scan.theme()).append("] - ")
                    .append(scan.violations().size()).append(" violating element(s)\n");
            Map<String, List<Violation>> byRule =
                    scan.violations().stream().collect(Collectors.groupingBy(Violation::ruleId, TreeMap::new, Collectors.toList()));
            byRule.forEach((rule, list) -> {
                Violation first = list.get(0);
                out.append("  ").append(rule).append(" (").append(first.impact()).append(", ")
                        .append(first.category().label()).append(") x").append(list.size()).append(": ")
                        .append(first.help()).append("\n");
                for (Violation v : list) {
                    out.append("    - ").append(v.selector()).append("\n      ").append(v.html()).append("\n");
                }
            });
        }
        return out.toString();
    }

    private static Map<String, Long> impactCounts(List<ScanSummary> scans) {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (String impact : List.of("critical", "serious", "moderate", "minor")) {
            counts.put(impact, scans.stream().flatMap(s -> s.violations().stream())
                    .filter(v -> impact.equals(v.impact())).count());
        }
        return counts;
    }

    /** Machine-readable report with the same data. */
    public static Map<String, Object> toJson(List<ScanSummary> scans) {
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("scanCount", scans.size());
        root.put("violationCount", scans.stream().mapToInt(s -> s.violations().size()).sum());
        root.put("impactCounts", impactCounts(scans));
        List<Map<String, Object>> pages = new ArrayList<>();
        for (ScanSummary scan : scans.stream()
                .sorted(Comparator.comparing(ScanSummary::page).thenComparing(ScanSummary::theme)).toList()) {
            Map<String, Object> page = new LinkedHashMap<>();
            page.put("page", scan.page());
            page.put("theme", scan.theme());
            page.put("violationCount", scan.violations().size());
            page.put("violations", scan.violations());
            pages.add(page);
        }
        root.put("pages", pages);
        return root;
    }

    public static void write(List<ScanSummary> scans) {
        String text = toText(scans);
        System.out.println(text);
        try {
            Files.createDirectories(DIR);
            Files.writeString(DIR.resolve("report.txt"), text);
            new ObjectMapper()
                    .enable(SerializationFeature.INDENT_OUTPUT)
                    .writeValue(DIR.resolve("report.json").toFile(), toJson(scans));
        } catch (IOException e) {
            System.err.println("Could not write accessibility report: " + e.getMessage());
        }
    }
}
