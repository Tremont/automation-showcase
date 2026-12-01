package dev.djuan.showcase.accessibility;

import org.testng.ISuite;
import org.testng.ISuiteListener;

/** Writes the combined accessibility report once the suite has finished. */
public class AccessibilityReportListener implements ISuiteListener {
    @Override
    public void onStart(ISuite suite) {
        AccessibilityReport.reset();
    }

    @Override
    public void onFinish(ISuite suite) {
        AccessibilityReport.write(AccessibilityReport.scans());
    }
}
