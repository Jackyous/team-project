package interface_adapter.set_budget;

/**
 * One category row in the Set Budget form, as text.
 */
public class SetBudgetCategoryRow {

    private final String name;
    private final String amount;

    public SetBudgetCategoryRow(String name, String amount) {
        this.name = name;
        this.amount = amount;
    }

    public String getName() {
        return name;
    }

    public String getAmount() {
        return amount;
    }
}