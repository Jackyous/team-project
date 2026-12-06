package entity;

import java.math.BigDecimal;
import java.util.List;

/**
 * An entity representing a user's daily spending limit, optionally divided into categories.
 */
public class Budget {

    public static final int MAX_CATEGORIES = 10;

    private final BigDecimal dailyLimit;
    private final List<BudgetCategory> categories;

    /**
     * Creates a budget with no categories.
     * @param dailyLimit the daily spending limit
     * @throws IllegalArgumentException if the limit is null or not greater than zero
     */
    public Budget(BigDecimal dailyLimit) {
        this(dailyLimit, List.of());
    }

    /**
     * Creates a budget divided into categories.
     * @param dailyLimit the daily spending limit
     * @param categories the categories (may be empty)
     * @throws IllegalArgumentException if the limit is invalid, names repeat,
     *     there are too many categories, or the amounts add up to more than the limit
     */
    public Budget(BigDecimal dailyLimit, List<BudgetCategory> categories) {
        if (dailyLimit == null || dailyLimit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Limit must be greater than zero");
        }
        final List<BudgetCategory> given = categories == null ? List.of() : categories;
        if (given.size() > MAX_CATEGORIES) {
            throw new IllegalArgumentException("You can have at most " + MAX_CATEGORIES + " categories.");
        }

        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < given.size(); i++) {
            for (int j = i + 1; j < given.size(); j++) {
                if (given.get(i).hasName(given.get(j).getName())) {
                    throw new IllegalArgumentException(
                            "Category names must be different: " + given.get(i).getName());
                }
            }
            total = total.add(given.get(i).getAllocation());
        }
        if (total.compareTo(dailyLimit) > 0) {
            throw new IllegalArgumentException("Category amounts (" + total.toPlainString()
                    + ") cannot add up to more than the daily budget (" + dailyLimit.toPlainString() + ").");
        }

        this.dailyLimit = dailyLimit;
        this.categories = List.copyOf(given);
    }

    public BigDecimal getLimit() {
        return dailyLimit;
    }

    public List<BudgetCategory> getCategories() {
        return categories;
    }

    /**
     * The part of the daily limit not set aside for any category.
     * @return the limit minus the category amounts
     */
    public BigDecimal getUnallocated() {
        BigDecimal total = BigDecimal.ZERO;
        for (BudgetCategory category : categories) {
            total = total.add(category.getAllocation());
        }
        return dailyLimit.subtract(total);
    }
}