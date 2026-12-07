package data_access;

import entity.Transaction;
import entity.Wallet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TransactionCategoryPersistenceTest {
    @TempDir Path directory;
    private final LocalDate today = LocalDate.of(2026, 12, 6);

    private Path file() {
        return directory.resolve("budgets.json");
    }

    private FileBudgetDataAccessObject open() {
        return new FileBudgetDataAccessObject(file().toString());
    }

    @Test
    void categorySurvivesRestart() throws Exception {
        FileBudgetDataAccessObject store = open();
        store.saveWallet("alice", new Wallet(new BigDecimal("100")));
        store.recordTransaction("alice", new Transaction(new BigDecimal("12.50"),
                Transaction.Type.EXPENSE, today, "Lunch", "Food"));
        store.recordTransaction("alice", new Transaction(BigDecimal.ONE,
                Transaction.Type.EXPENSE, today, "Gum"));

        List<Transaction> loaded = open().getTransactions("alice");
        assertEquals("Food", loaded.get(0).getCategory());
        assertEquals("", loaded.get(1).getCategory());
    }

    @Test
    void oldRecordsWithoutACategoryReadAsUncategorized() throws Exception {
        Files.writeString(file(), "{\"alice\":{\"balance\":\"100\",\"transactions\":["
                + "{\"amount\":\"2\",\"type\":\"EXPENSE\",\"date\":\"2026-09-29\",\"description\":\"Old\"}]}}");

        assertEquals("", open().getTransactions("alice").get(0).getCategory());
    }
}