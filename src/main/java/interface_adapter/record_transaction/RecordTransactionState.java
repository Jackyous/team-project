package interface_adapter.record_transaction;

import entity.Transaction;

import java.util.List;

/**
 * The state for the Record Transaction View Model.
 */
public class RecordTransactionState {

    private String amount = "";
    private String description = "";
    private Transaction.Type type = Transaction.Type.EXPENSE;
    private String error;
    private String successMessage;
    private List<String> categoryNames = List.of();
    private String category = "";   // "" means "No category"

    public List<String> getCategoryNames() {
        return categoryNames;
    }

    public void setCategoryNames(List<String> categoryNames) {
        this.categoryNames = categoryNames == null ? List.of() : List.copyOf(categoryNames);
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category == null ? "" : category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public Transaction.Type getType() {
        return type;
    }

    public void setType(Transaction.Type type) {
        this.type = type;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getSuccessMessage() {
        return successMessage;
    }

    public void setSuccessMessage(String successMessage) {
        this.successMessage = successMessage;
    }
}