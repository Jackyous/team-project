package use_case.record_transaction;

import entity.Transaction;

/**
 * Input for recording a transaction.
 */
public class RecordTransactionInputData {

    private final String amount;
    private final Transaction.Type type;
    private final String description;
    private final String category;

    public RecordTransactionInputData(String amount, Transaction.Type type) {
        this(amount, type, "", "");
    }

    public RecordTransactionInputData(String amount, Transaction.Type type, String description) {
        this(amount, type, description, "");
    }

    public RecordTransactionInputData(String amount, Transaction.Type type,
                                      String description, String category) {
        this.amount = amount;
        this.type = type;
        this.description = description;
        this.category = category == null ? "" : category;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public String getAmount() {
        return amount;
    }

    public Transaction.Type getType() {
        return type;
    }
}