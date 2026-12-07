package entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TransactionCategoryTest {
    private final LocalDate day = LocalDate.of(2026, 12, 6);

    @Test
    void categoryDefaultsToEmpty() {
        Transaction t = new Transaction(BigDecimal.ONE, Transaction.Type.EXPENSE, day, "Lunch");
        assertEquals("", t.getCategory());
    }

    @Test
    void categoryIsKeptAndTrimmed() {
        Transaction t = new Transaction(BigDecimal.ONE, Transaction.Type.EXPENSE, day, "Lunch", "  Food ");
        assertEquals("Food", t.getCategory());
    }

    @Test
    void nullCategoryBecomesEmpty() {
        Transaction t = new Transaction(BigDecimal.ONE, Transaction.Type.EXPENSE, day, "Lunch", null);
        assertEquals("", t.getCategory());
    }
}