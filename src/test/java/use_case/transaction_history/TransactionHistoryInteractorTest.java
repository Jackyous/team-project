package use_case.transaction_history;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.InMemoryTransactionDataAccessObject;
import data_access.InMemoryUserDataAccessObject;
import entity.Transaction;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class TransactionHistoryInteractorTest {
  private final Clock clock =
      Clock.fixed(Instant.parse("2026-11-29T00:30:00Z"), ZoneId.of("America/Toronto"));
  private final InMemoryUserDataAccessObject users = new InMemoryUserDataAccessObject();
  private final InMemoryTransactionDataAccessObject store =
      new InMemoryTransactionDataAccessObject(users);
  private TransactionHistoryOutputData result;
  private String error;
  private final TransactionHistoryOutputBoundary presenter =
      new TransactionHistoryOutputBoundary() {
        @Override
        public void prepareSuccessView(TransactionHistoryOutputData data) {
          result = data;
          error = null;
        }

        @Override
        public void prepareFailView(String message) {
          result = null;
          error = message;
        }
      };

  private void add(String user, String date, String description, Transaction.Type type) {
    store.save(user, new Transaction(BigDecimal.ONE, type, LocalDate.parse(date), description));
  }

  private void execute(String user, Clock when) {
    users.setCurrentUsername(user);
    new TransactionHistoryInteractor(store, presenter, when).execute();
  }

  @Test
  void inclusiveUtcRangeIncludesTodayAndPreviousSixtyDays() {
    add("alice", "2026-09-29", "too old", Transaction.Type.EXPENSE);
    add("alice", "2026-09-30", "first day", Transaction.Type.EXPENSE);
    add("alice", "2026-11-28", "yesterday", Transaction.Type.INCOME);
    add("alice", "2026-11-29", "today first", Transaction.Type.EXPENSE);
    add("alice", "2026-11-29", "today second", Transaction.Type.INCOME);
    add("alice", "2026-11-30", "future", Transaction.Type.EXPENSE);
    add("bob", "2026-11-29", "other account", Transaction.Type.EXPENSE);
    execute("alice", clock);
    assertNull(error);
    assertEquals(LocalDate.of(2026, 9, 30), result.getFromDate());
    assertEquals(LocalDate.of(2026, 11, 29), result.getToDate());
    assertEquals(List.of("today second", "today first", "yesterday", "first day"), descriptions());
    assertEquals("INCOME", result.getEntries().get(0).getType());
    assertEquals(6, store.getTransactions("alice").size());
  }

  @Test
  void orderIsMostRecentlyRecordedRatherThanSortedByTransactionDate() {
    add("alice", "2026-11-29", "recorded first", Transaction.Type.INCOME);
    add("alice", "2026-10-01", "recorded second", Transaction.Type.EXPENSE);
    execute("alice", clock);
    assertEquals(List.of("recorded second", "recorded first"), descriptions());
    execute("alice", clock);
    assertEquals(List.of("recorded second", "recorded first"), descriptions());
    assertEquals("recorded first", store.getTransactions("alice").get(0).getDescription());
  }

  @Test
  void reopeningOnNextUtcDayAdvancesWindowWithoutDeletingOldRecords() {
    add("alice", "2026-09-30", "edge", Transaction.Type.EXPENSE);
    execute("alice", clock);
    assertEquals(1, result.getEntries().size());
    execute("alice", Clock.offset(clock, Duration.ofDays(1)));
    assertTrue(result.getEntries().isEmpty());
    assertEquals(LocalDate.of(2026, 10, 1), result.getFromDate());
    assertEquals(1, store.getTransactions("alice").size());
  }

  @Test
  void noBudgetRequiredAndAccountSwitchReadsNewUsersRecords() {
    add("alice", "2026-11-29", "Alice", Transaction.Type.EXPENSE);
    add("google:subject", "2026-11-29", "Google", Transaction.Type.INCOME);
    execute("alice", clock);
    assertEquals(List.of("Alice"), descriptions());
    execute("google:subject", clock);
    assertEquals(List.of("Google"), descriptions());
    execute("new-user", clock);
    assertTrue(result.getEntries().isEmpty());
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   "})
  void missingLoginIsAnError(String user) {
    execute(user, clock);
    assertNull(result);
    assertEquals("Please sign in to view transaction history.", error);
  }

  @Test
  void storageFailureIsNotReportedAsEmptyHistory() {
    TransactionHistoryDataAccessInterface broken =
        new TransactionHistoryDataAccessInterface() {
          @Override
          public String getCurrentUsername() {
            return "alice";
          }

          @Override
          public List<Transaction> getTransactions(String user) {
            throw new IllegalStateException("bad data");
          }
        };
    new TransactionHistoryInteractor(broken, presenter, clock).execute();
    assertNull(result);
    assertEquals("Could not load transaction history. Please try again.", error);
  }

  @Test
  void windowCrossesLeapDayAndYearBoundaryByUtcCalendarDays() {
    add("alice", "2027-12-31", "outside", Transaction.Type.EXPENSE);
    add("alice", "2028-01-01", "edge", Transaction.Type.EXPENSE);
    add("alice", "2028-02-29", "leap day", Transaction.Type.INCOME);
    add("alice", "2028-03-01", "today", Transaction.Type.EXPENSE);
    execute(
        "alice", Clock.fixed(Instant.parse("2028-03-01T00:01:00Z"), ZoneId.of("America/Toronto")));
    assertEquals(LocalDate.of(2028, 1, 1), result.getFromDate());
    assertEquals(LocalDate.of(2028, 3, 1), result.getToDate());
    assertEquals(List.of("today", "leap day", "edge"), descriptions());
    assertThrows(UnsupportedOperationException.class, () -> result.getEntries().clear());
    assertEquals(4, store.getTransactions("alice").size());
  }

  @Test
  void defaultConstructorUsesTodaysUtcWindow() {
    users.setCurrentUsername("alice");
    LocalDate before = LocalDate.now(java.time.ZoneOffset.UTC);
    new TransactionHistoryInteractor(store, presenter).execute();
    LocalDate after = LocalDate.now(java.time.ZoneOffset.UTC);
    assertNull(error);
    assertTrue(result.getToDate().equals(before) || result.getToDate().equals(after));
    assertEquals(result.getToDate().minusDays(60), result.getFromDate());
    assertTrue(result.getEntries().isEmpty());
  }

  @Test
  void ioFailureIsNotPresentedAsEmptyHistory() {
    TransactionHistoryDataAccessInterface broken =
        new TransactionHistoryDataAccessInterface() {
          @Override
          public String getCurrentUsername() {
            return "alice";
          }

          @Override
          public List<Transaction> getTransactions(String user) {
            throw new java.io.UncheckedIOException(new java.io.IOException("Offline storage"));
          }
        };
    new TransactionHistoryInteractor(broken, presenter, clock).execute();
    assertNull(result);
    assertEquals("Could not load transaction history. Please try again.", error);
  }

  private List<String> descriptions() {
    return result.getEntries().stream()
        .map(TransactionHistoryOutputData.Entry::getDescription)
        .collect(Collectors.toList());
  }
}
