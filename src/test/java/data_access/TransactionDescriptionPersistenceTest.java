package data_access;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Transaction;
import entity.Wallet;
import interface_adapter.transaction_history.TransactionHistoryPresenter;
import interface_adapter.transaction_history.TransactionHistoryViewModel;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.transaction_history.TransactionHistoryInteractor;

class TransactionDescriptionPersistenceTest {
  @TempDir Path directory;
  private final LocalDate today = LocalDate.of(2026, 11, 29);
  private final Clock clock = Clock.fixed(Instant.parse("2026-11-29T12:00:00Z"), ZoneOffset.UTC);

  private Path file() {
    return directory.resolve("budgets.json");
  }

  private FileBudgetDataAccessObject open() {
    return new FileBudgetDataAccessObject(file().toString());
  }

  @Test
  void descriptionsSurviveRestartWithoutChangingBalancesOrAccountIsolation() throws Exception {
    FileBudgetDataAccessObject store = open();
    store.saveWallet("alice", new Wallet(new BigDecimal("500")));
    store.saveWallet("google:subject", new Wallet(new BigDecimal("50")));
    String description = "점심 😀\n<html>\"quoted\" & \\ notes";
    store.recordTransaction(
        "alice",
        new Transaction(new BigDecimal("12.50"), Transaction.Type.EXPENSE, today, description));
    store.recordTransaction(
        "google:subject",
        new Transaction(new BigDecimal("1"), Transaction.Type.INCOME, today, "Gift"));
    FileBudgetDataAccessObject restarted = open();
    assertEquals(description, restarted.getTransactions("alice").get(0).getDescription());
    assertEquals(0, new BigDecimal("487.50").compareTo(restarted.getWallet("alice").getBalance()));
    assertEquals(
        0, new BigDecimal("51").compareTo(restarted.getWallet("google:subject").getBalance()));
    assertEquals("Gift", restarted.getTransactions("google:subject").get(0).getDescription());
    assertEquals(today, restarted.getTransactions("alice").get(0).getDate());
  }

  @Test
  void legacyRecordsStayReadableAndHistoryDoesNotWriteOrDeleteData() throws Exception {
    Files.writeString(
        file(),
        "{\"alice\":{\"balance\":\"100\",\"transactions\":["
            + "{\"amount\":\"2\",\"type\":\"EXPENSE\",\"date\":\"2026-09-29\"},"
            + "{\"amount\":\"5\",\"type\":\"INCOME\",\"date\":\"2026-11-29\"}]}}");
    FileBudgetDataAccessObject store = open();
    assertEquals("", store.getTransactions("alice").get(1).getDescription());
    store.recordTransaction(
        "alice", new Transaction(BigDecimal.ONE, Transaction.Type.EXPENSE, today, "Lunch"));
    FileBudgetDataAccessObject restarted = open();
    final byte[] before = Files.readAllBytes(file());
    InMemoryUserDataAccessObject users = new InMemoryUserDataAccessObject();
    users.setCurrentUsername("alice");
    TransactionHistoryViewModel model = new TransactionHistoryViewModel();
    new TransactionHistoryInteractor(
            new FileTransactionDataAccessObject(users, restarted),
            new TransactionHistoryPresenter(model),
            clock)
        .execute();
    assertEquals(2, model.getState().getRows().size());
    assertEquals("Lunch", model.getState().getRows().get(0).getDescription());
    assertEquals("No description", model.getState().getRows().get(1).getDescription());
    assertEquals(3, restarted.getTransactions("alice").size());
    assertArrayEquals(before, Files.readAllBytes(file()));
  }

  @Test
  void wrongDescriptionTypeInFileProducesReadError() throws Exception {
    Files.writeString(
        file(),
        "{\"alice\":{\"transactions\":[{\"amount\":\"1\",\"type\":\"EXPENSE\","
            + "\"date\":\"2026-11-29\",\"description\":123}]}}");
    InMemoryUserDataAccessObject users = new InMemoryUserDataAccessObject();
    users.setCurrentUsername("alice");
    TransactionHistoryViewModel model = new TransactionHistoryViewModel();
    new TransactionHistoryInteractor(
            new FileTransactionDataAccessObject(users, open()),
            new TransactionHistoryPresenter(model),
            clock)
        .execute();
    assertTrue(model.getState().isError());
    assertTrue(model.getState().getRows().isEmpty());
  }
}
