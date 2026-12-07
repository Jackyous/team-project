package use_case.record_transaction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Transaction;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** Complements description/amount validation tests with storage and input failures. */
class RecordTransactionInteractorTest {
  private final Store store = new Store();
  private final Result result = new Result();
  private final Clock clock = Clock.fixed(Instant.parse("2026-11-29T12:00:00Z"), ZoneOffset.UTC);

  @ParameterizedTest
  @EnumSource(Transaction.Type.class)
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

  @Test
  void failedSaveReportsFailureWithoutSuccess() {
    store.failSave = true;
    execute(new RecordTransactionInputData("12.50", Transaction.Type.EXPENSE, "Lunch"));
    assertEquals(1, store.attempts);
    assertNull(store.saved);
    assertEquals(0, result.successes);
    assertEquals(1, result.failures);
    assertTrue(result.error.contains("save"));
  }

  @Test
  void nullInputIsRejectedWithoutSaving() {
    execute(null);
    assertRejected();
  }

  @Test
  void missingTransactionTypeIsRejectedWithoutSaving() {
    execute(new RecordTransactionInputData("12.50", null, "Lunch"));
    assertRejected();
  }

  @Test
  void whitespaceSessionIsRejectedWithoutSaving() {
    store.username = "   ";
    execute(new RecordTransactionInputData("12.50", Transaction.Type.INCOME, "Gift"));
    assertRejected();
  }

  @Test
  void recordingUsesUtcAcrossLocalMidnightLeapDayAndDst() {
    for (String instant :
        new String[] {"2028-03-01T00:01:00Z", "2026-03-08T07:01:00Z", "2026-11-01T06:01:00Z"}) {
      for (String zone : new String[] {"America/Toronto", "Asia/Seoul", "Pacific/Honolulu"}) {
        Clock localClock = Clock.fixed(Instant.parse(instant), ZoneId.of(zone));
        new RecordTransactionInteractor(store, result, localClock)
            .execute(new RecordTransactionInputData("12.50", Transaction.Type.EXPENSE, "Lunch"));
        assertEquals(
            LocalDate.ofInstant(Instant.parse(instant), ZoneOffset.UTC), store.saved.getDate());
        assertEquals("alice", store.savedUser);
      }
    }
    assertEquals(9, store.attempts);
    assertEquals(9, result.successes);
    assertEquals(0, result.failures);
  }

  @Test
  void failedSaveCanBeRetriedWithoutDuplicateSuccessfulRecords() {
    store.failSave = true;
    RecordTransactionInputData input =
        new RecordTransactionInputData("1.00", Transaction.Type.INCOME, "Gift");
    execute(input);
    assertEquals(0, result.successes);
    assertNull(store.saved);
    store.failSave = false;
    execute(input);
    assertEquals(2, store.attempts);
    assertEquals(1, result.successes);
    assertEquals(1, result.failures);
    assertEquals(new BigDecimal("1.00"), store.saved.getAmount());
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
    int successes;
    int failures;
    String error;

    @Override
    public void prepareSuccessView() {
      successes++;
    }

    @Override
    public void prepareFailView(String message) {
      failures++;
      error = message;
    }
  }

  private static class Store implements RecordTransactionDataAccessInterface {
    String username = "alice";
    String savedUser;
    int attempts;
    boolean failSave;
    Transaction saved;

    @Override
    public String getCurrentUsername() {
      return username;
    }

    @Override
    public void save(String user, Transaction transaction) throws IOException {
      attempts++;
      if (failSave) {
        throw new IOException("disk unavailable");
      }
      savedUser = user;
      saved = transaction;
    }
  }
}
