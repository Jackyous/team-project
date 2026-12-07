package use_case.record_transaction;

import entity.Transaction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;

/** Complements description/amount validation tests with storage and input failures. */
class RecordTransactionInteractorTest {
    private final Store store = new Store();
    private final Result result = new Result();
    private final Clock clock = Clock.fixed(Instant.parse("2026-11-29T12:00:00Z"), ZoneOffset.UTC);

    @ParameterizedTest @EnumSource(Transaction.Type.class)
    void recordsExactlyOnceForSignedInAccount(Transaction.Type type) {
        execute(new RecordTransactionInputData("12.50", type, " Lunch "));
        assertEquals(1, store.attempts);
        assertEquals("alice", store.savedUser);
        assertEquals(new BigDecimal("12.50"), store.saved.getAmount());
        assertEquals(type, store.saved.getType());
        assertEquals("Lunch", store.saved.getDescription());
        assertEquals(LocalDate.of(2026, 11, 29), store.saved.getDate());
        assertEquals(1, result.successes);
        assertEquals(0, result.failures);
    }
    @Test void failedSaveReportsFailureWithoutSuccess() {
        store.failSave = true;
        execute(new RecordTransactionInputData("12.50", Transaction.Type.EXPENSE, "Lunch"));
        assertEquals(1, store.attempts);
        assertNull(store.saved);
        assertEquals(0, result.successes);
        assertEquals(1, result.failures);
        assertTrue(result.error.contains("save"));
    }
    @Test void nullInputIsRejectedWithoutSaving() {
        execute(null);
        assertRejected();
    }
    @Test void missingTransactionTypeIsRejectedWithoutSaving() {
        execute(new RecordTransactionInputData("12.50", null, "Lunch"));
        assertRejected();
    }
    @Test void whitespaceSessionIsRejectedWithoutSaving() {
        store.username = "   ";
        execute(new RecordTransactionInputData("12.50", Transaction.Type.INCOME, "Gift"));
        assertRejected();
    }

    @Test void expenseKeepsKnownCategoryWithStoredSpelling() {
        execute(new RecordTransactionInputData("5", Transaction.Type.EXPENSE, "Lunch", " food "));
        assertEquals(1, result.successes);
        assertEquals("Food", store.saved.getCategory());
    }
    @Test void expenseWithBlankCategoryIsUncategorized() {
        execute(new RecordTransactionInputData("5", Transaction.Type.EXPENSE, "Lunch", ""));
        assertEquals(1, result.successes);
        assertEquals("", store.saved.getCategory());
    }
    @Test void unknownCategoryIsRejectedWithoutSaving() {
        execute(new RecordTransactionInputData("5", Transaction.Type.EXPENSE, "Rent", "Rent"));
        assertRejected();
    }
    @Test void incomeIgnoresCategoryEvenIfUnknown() {
        execute(new RecordTransactionInputData("5", Transaction.Type.INCOME, "Gift", "Rent"));
        assertEquals(1, result.successes);
        assertEquals("", store.saved.getCategory());
    }
    @Test void categoryRemovedSinceTheScreenOpenedIsRejected() {
        store.categories = java.util.List.of();
        execute(new RecordTransactionInputData("5", Transaction.Type.EXPENSE, "Lunch", "Food"));
        assertRejected();
    }

    private void execute(RecordTransactionInputData input) {
        new RecordTransactionInteractor(store, result, clock).execute(input);
    }
    private void assertRejected() {
        assertEquals(0, store.attempts);
        assertEquals(0, result.successes);
        assertEquals(1, result.failures);
        assertNotNull(result.error);
    }
    private static class Result implements RecordTransactionOutputBoundary {
        int successes, failures;
        String error;
        @Override public void prepareSuccessView() { successes++; }
        @Override public void prepareFailView(String message) { failures++; error = message; }
    }
    private static class Store implements RecordTransactionDataAccessInterface {
        String username = "alice", savedUser;
        int attempts;
        boolean failSave;
        Transaction saved;
        java.util.List<String> categories = java.util.List.of("Food", "Fun");
        @Override public String getCurrentUsername() { return username; }
        @Override public java.util.List<String> getCategoryNames(String user) { return categories; }
        @Override public void save(String user, Transaction transaction) throws IOException {
            attempts++;
            if (failSave) { throw new IOException("disk unavailable"); }
            savedUser = user; saved = transaction;
        }
    }
}
