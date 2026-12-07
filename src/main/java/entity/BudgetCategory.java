package entity;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Set;

/**
 * A named share of a user's daily budget.
 */
public class BudgetCategory {

    public static final int MAX_NAME_LENGTH = 30;

    // These would clash with the "No category" dropdown entry and the progress line.
    private static final Set<String> RESERVED_NAMES = Set.of("no category", "uncategorized");

    private final String name;
    private final BigDecimal allocation;

    /**
     * Creates a category.
     * @param name the category name
     * @param allocation the daily amount set aside for this category
     * @throws IllegalArgumentException if the name or amount is invalid
     */
    public BudgetCategory(String name, BigDecimal allocation) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Category name is required.");
        }
        final String trimmed = name.strip();
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException(
                    "Category name must be " + MAX_NAME_LENGTH + " characters or fewer.");
        }
        if (RESERVED_NAMES.contains(trimmed.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("\"" + trimmed + "\" is not available as a category name.");
        }
        if (allocation == null || allocation.signum() <= 0) {
            throw new IllegalArgumentException("Category amount must be greater than zero.");
        }
        this.name = trimmed;
        this.allocation = allocation;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getAllocation() {
        return allocation;
    }

    /**
     * Category names are compared ignoring case.
     * @param other a name to compare with
     * @return true if the names match
     */
    public boolean hasName(String other) {
        return other != null && name.equalsIgnoreCase(other.strip());
    }
}