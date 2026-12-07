package use_case.set_budget;

/**
 * One category row as typed by the user, before validation.
 */
public class SetBudgetCategoryInput {

    private final String name;
    private final String amountText;

    public SetBudgetCategoryInput(String name, String amountText) {
        this.name = name;
        this.amountText = amountText;
    }

    String getName() {
        return name;
    }

    String getAmountText() {
        return amountText;
    }
}