package entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;

public class Transaction {

    public enum Type {
        INCOME,
        EXPENSE
    }

    private final BigDecimal amount;
    private final Type type;
    private final LocalDate date;
    private final String description;
    private final String category;

    public Transaction(BigDecimal amount, Type type) {
        this(amount, type, LocalDate.now(ZoneOffset.UTC));
    }

    public Transaction(BigDecimal amount, Type type, LocalDate date) {
        this(amount, type, date, "");
    }

    /** Empty descriptions are supported for records saved before descriptions existed. */
    public Transaction(BigDecimal amount, Type type, LocalDate date, String description) {
        this(amount, type, date, description, "");
    }

    /** An empty category means the transaction is not assigned to any budget category. */
    public Transaction(BigDecimal amount, Type type, LocalDate date, String description,
                       String category) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be positive.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Transaction type is required.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Transaction date is required.");
        }

        this.amount = amount;
        this.type = type;
        this.date = date;
        this.description = description == null ? "" : description;
        this.category = category == null ? "" : category.strip();
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Type getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDate() {
        return date;
    }
}