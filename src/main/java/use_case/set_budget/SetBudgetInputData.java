package use_case.set_budget;

import java.util.List;

/**
 * The input data for the Set Budget Use Case.
 */
public class SetBudgetInputData {

    private final String username;
    private final String dailyLimitText;
    private final String balanceText;
    private final List<SetBudgetCategoryInput> categories;

    public SetBudgetInputData(String username, String dailyLimitText, String balanceText) {
        this(username, dailyLimitText, balanceText, List.of());
    }

    public SetBudgetInputData(String username, String dailyLimitText, String balanceText,
                              List<SetBudgetCategoryInput> categories) {
        this.username = username;
        this.dailyLimitText = dailyLimitText;
        this.balanceText = balanceText;
        this.categories = categories == null ? List.of() : List.copyOf(categories);
    }

    String getUsername() {
        return username;
    }

    String getDailyLimitText() {
        return dailyLimitText;
    }

    String getBalanceText() {
        return balanceText;
    }

    List<SetBudgetCategoryInput> getCategories() {
        return categories;
    }
}