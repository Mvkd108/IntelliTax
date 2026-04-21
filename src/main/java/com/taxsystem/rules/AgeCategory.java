package com.taxsystem.rules;

/**
 * Enum representing age categories for tax calculation.
 * Different tax slabs apply based on the taxpayer's age.
 */
public enum AgeCategory {
    BELOW_60("Below 60 years", 0, 59),
    SENIOR_60_80("Senior Citizen (60-80 years)", 60, 80),
    SUPER_SENIOR_ABOVE_80("Super Senior Citizen (Above 80 years)", 81, Integer.MAX_VALUE);

    private final String displayName;
    private final int minAge;
    private final int maxAge;

    AgeCategory(String displayName, int minAge, int maxAge) {
        this.displayName = displayName;
        this.minAge = minAge;
        this.maxAge = maxAge;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getMinAge() {
        return minAge;
    }

    public int getMaxAge() {
        return maxAge;
    }

    /**
     * Factory method to get the age category from an age value.
     *
     * @param age the age in years
     * @return the corresponding AgeCategory
     * @throws IllegalArgumentException if age is negative
     */
    public static AgeCategory fromAge(int age) {
        if (age < 0) {
            throw new IllegalArgumentException("Age cannot be negative");
        }

        for (AgeCategory category : values()) {
            if (age >= category.minAge && age <= category.maxAge) {
                return category;
            }
        }

        // Default to below 60 if no match (should not happen)
        return BELOW_60;
    }
}
