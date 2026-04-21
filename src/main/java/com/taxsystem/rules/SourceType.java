package com.taxsystem.rules;

/**
 * Enum representing the type of legal source for a tax rule.
 */
public enum SourceType {
    ACT("Income Tax Act, 1961"),
    RULES("Income Tax Rules, 1962"),
    NOTIFICATION("Government Notification"),
    CIRCULAR("CBDT Circular"),
    FAQ("Frequently Asked Questions"),
    PORTAL_GUIDANCE("Income Tax Portal Guidance");

    private final String displayName;

    SourceType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
