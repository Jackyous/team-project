package interface_adapter.transaction_history;

import java.util.List;

public final class TransactionHistoryState {
    private final String dateRange;
    private final List<Row> rows;
    private final String message;
    private final boolean error;

    public TransactionHistoryState(String dateRange, List<Row> rows, String message, boolean error) {
        this.dateRange = dateRange;
        this.rows = List.copyOf(rows);
        this.message = message;
        this.error = error;
    }

    public String getDateRange() { return dateRange; }
    public List<Row> getRows() { return rows; }
    public String getMessage() { return message; }
    public boolean isError() { return error; }

    public static final class Row {
        private final String description;
        private final String type;
        private final String amount;

        public Row(String description, String type, String amount) {
            this.description = description;
            this.type = type;
            this.amount = amount;
        }

        public String getDescription() { return description; }
        public String getType() { return type; }
        public String getAmount() { return amount; }
        public boolean isExpense() { return "EXPENSE".equals(type); }
    }
}
