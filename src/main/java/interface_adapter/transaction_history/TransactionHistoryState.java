package interface_adapter.transaction_history;

import java.util.List;

/** Stores the values displayed by the transaction history view. */
public final class TransactionHistoryState {
  private final String dateRange;
  private final List<Row> rows;
  private final String message;
  private final boolean error;

  /** Creates a transaction history state value from the supplied fields. */
  public TransactionHistoryState(String dateRange, List<Row> rows, String message, boolean error) {
    this.dateRange = dateRange;
    this.rows = List.copyOf(rows);
    this.message = message;
    this.error = error;
  }

  public String getDateRange() {
    return dateRange;
  }

  public List<Row> getRows() {
    return rows;
  }

  public String getMessage() {
    return message;
  }

  public boolean isError() {
    return error;
  }

  /** Carries the formatted values displayed in one transaction history row. */
  public static final class Row {
    private final String description;
    private final String type;
    private final String amount;

    /** Creates a row value from the supplied fields. */
    public Row(String description, String type, String amount) {
      this.description = description;
      this.type = type;
      this.amount = amount;
    }

    public String getDescription() {
      return description;
    }

    public String getType() {
      return type;
    }

    public String getAmount() {
      return amount;
    }

    public boolean isExpense() {
      return "EXPENSE".equals(type);
    }
  }
}
