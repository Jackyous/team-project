package use_case.transaction_history;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class TransactionHistoryOutputData {
    private final LocalDate fromDate;
    private final LocalDate toDate;
    private final List<Entry> entries;

    public TransactionHistoryOutputData(LocalDate fromDate, LocalDate toDate, List<Entry> entries) {
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.entries = List.copyOf(entries);
    }

    public LocalDate getFromDate() { return fromDate; }
    public LocalDate getToDate() { return toDate; }
    public List<Entry> getEntries() { return entries; }

    public static final class Entry {
        private final String description;
        private final String type;
        private final BigDecimal amount;

        public Entry(String description, String type, BigDecimal amount) {
            this.description = description;
            this.type = type;
            this.amount = amount;
        }

        public String getDescription() { return description; }
        public String getType() { return type; }
        public BigDecimal getAmount() { return amount; }
    }
}
