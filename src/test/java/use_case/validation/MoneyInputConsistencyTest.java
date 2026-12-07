package use_case.validation;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.FileBudgetDataAccessObject;
import data_access.FileTransactionDataAccessObject;
import data_access.InMemorySetBudgetDataAccessObject;
import data_access.InMemoryTransactionDataAccessObject;
import data_access.InMemoryUserDataAccessObject;
import entity.Transaction;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import use_case.record_transaction.RecordTransactionInputData;
import use_case.record_transaction.RecordTransactionInteractor;
import use_case.record_transaction.RecordTransactionOutputBoundary;
import use_case.set_budget.SetBudgetInputData;
import use_case.set_budget.SetBudgetInteractor;
import use_case.set_budget.SetBudgetOutputBoundary;
import use_case.set_budget.SetBudgetOutputData;

/** Exercise the public use cases so all three money fields stay consistent. */
class MoneyInputConsistencyTest {
  private static final String USER = "alice";
  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2026-11-30T00:30:00Z"), ZoneOffset.UTC);
  private static final LocalDate TODAY = LocalDate.now(CLOCK);
  @TempDir Path directory;

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(
      strings = {
        " ",
        "\t\n",
        "1.234",
        "1.000",
        "0.001",
        "50000.01",
        "50001",
        "1e3",
        "1E+3",
        "1E-2",
        "+1",
        "-1",
        "-0",
        "-0.00",
        "1,000",
        "$1.00",
        "1 0",
        "0 .50",
        ".50",
        "10.",
        "NaN",
        "Infinity",
        "１２",
        "١",
        "1_000",
        "999999999999999999999",
        "000000000000000000001"
      })
  void rejectsInvalidInputInEveryFieldWithoutSaving(String text) {
    assertRejectedTransaction(text);
    assertRejectedBudget(text, "100");
    assertRejectedBudget("100", text);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "0.01",
        "1",
        "10",
        "10.5",
        "10.50",
        "50000",
        "50000.0",
        "50000.00",
        "00012.50",
        " 12.50 ",
        "\t12.50\n",
        "\u200212.50\u2002"
      })
  void acceptsSamePositiveAmountsWithoutRoundingInEveryField(String text) {
    BigDecimal expected = new BigDecimal(text.strip());
    InMemoryUserDataAccessObject users = signedInUser();
    InMemoryTransactionDataAccessObject transactions =
        new InMemoryTransactionDataAccessObject(users);
    Result recordResult = new Result();
    new RecordTransactionInteractor(transactions, recordResult, CLOCK)
        .execute(new RecordTransactionInputData(text, Transaction.Type.EXPENSE, "Lunch"));
    recordResult.assertSuccess();
    // BigDecimal.equals also checks scale, so parsing must not round or rescale.
    assertEquals(expected, transactions.getTransactions(USER).get(0).getAmount());

    InMemorySetBudgetDataAccessObject budgets = new InMemorySetBudgetDataAccessObject();
    Result budgetResult = new Result();
    new SetBudgetInteractor(budgets, budgetResult, CLOCK)
        .execute(new SetBudgetInputData(USER, text, text));
    budgetResult.assertSuccess();
    assertEquals(expected, budgets.getBudget(USER, TODAY).getLimit());
    assertEquals(expected, budgets.getWallet(USER).getBalance());
  }

  @ParameterizedTest
  @ValueSource(strings = {"0", "0.0", "0.00", " 00.00 "})
  void zeroIsAllowedOnlyForStartingBalance(String text) {
    assertRejectedTransaction(text);
    assertRejectedBudget(text, "100");

    InMemorySetBudgetDataAccessObject budgets = new InMemorySetBudgetDataAccessObject();
    Result result = new Result();
    new SetBudgetInteractor(budgets, result, CLOCK)
        .execute(new SetBudgetInputData(USER, "0.01", text));
    result.assertSuccess();
    assertEquals(0, budgets.getWallet(USER).getBalance().signum());
  }

  @Test
  void invalidSetupDoesNotCreateFileAndRetryCanUseZeroBalance() {
    Path file = directory.resolve("budgets.json");
    FileBudgetDataAccessObject store = new FileBudgetDataAccessObject(file.toString());
    Result invalid = new Result();
    new SetBudgetInteractor(store, invalid, CLOCK)
        .execute(new SetBudgetInputData(USER, "100", "-1"));
    invalid.assertFailure();
    assertFalse(Files.exists(file));
    assertFalse(store.hasBudget(USER));
    assertNull(store.getWallet(USER));

    Result retry = new Result();
    new SetBudgetInteractor(store, retry, CLOCK).execute(new SetBudgetInputData(USER, "100", "0"));
    retry.assertSuccess();
    FileBudgetDataAccessObject reloaded = new FileBudgetDataAccessObject(file.toString());
    assertEquals(0, reloaded.getWallet(USER).getBalance().signum());
    assertEquals(new BigDecimal("100"), reloaded.getDailyLimit(USER, TODAY));
  }

  @Test
  void invalidEditsLeavePersistedBudgetWalletAndTransactionsUntouched() throws Exception {
    Path file = directory.resolve("budgets.json");
    FileBudgetDataAccessObject store = new FileBudgetDataAccessObject(file.toString());
    Result setup = new Result();
    new SetBudgetInteractor(store, setup, CLOCK)
        .execute(new SetBudgetInputData(USER, "100", "200"));
    setup.assertSuccess();
    byte[] before = Files.readAllBytes(file);

    Result invalidBudget = new Result();
    new SetBudgetInteractor(store, invalidBudget, CLOCK)
        .execute(new SetBudgetInputData(USER, "100.001", ""));
    invalidBudget.assertFailure();
    assertArrayEquals(before, Files.readAllBytes(file));

    Result invalidTransaction = new Result();
    new RecordTransactionInteractor(
            new FileTransactionDataAccessObject(signedInUser(), store), invalidTransaction, CLOCK)
        .execute(new RecordTransactionInputData("50000.01", Transaction.Type.INCOME, "Salary"));
    invalidTransaction.assertFailure();
    assertArrayEquals(before, Files.readAllBytes(file));
    assertTrue(store.getTransactions(USER).isEmpty());
    assertEquals(new BigDecimal("200"), store.getWallet(USER).getBalance());
  }

  @Test
  void accumulatedBalanceMayExceedInputMaximumAndBudgetEditsPreserveIt() {
    Path file = directory.resolve("budgets.json");
    FileBudgetDataAccessObject store = new FileBudgetDataAccessObject(file.toString());
    Result setup = new Result();
    new SetBudgetInteractor(store, setup, CLOCK)
        .execute(new SetBudgetInputData(USER, "50000.00", "50000.00"));
    setup.assertSuccess();

    for (String income : new String[] {"50000.00", "0.01"}) {
      Result recorded = new Result();
      new RecordTransactionInteractor(
              new FileTransactionDataAccessObject(signedInUser(), store), recorded, CLOCK)
          .execute(new RecordTransactionInputData(income, Transaction.Type.INCOME, "Salary"));
      recorded.assertSuccess();
    }
    FileBudgetDataAccessObject reloaded = new FileBudgetDataAccessObject(file.toString());
    assertEquals(new BigDecimal("100000.01"), reloaded.getWallet(USER).getBalance());

    Result edited = new Result();
    new SetBudgetInteractor(reloaded, edited, CLOCK)
        .execute(new SetBudgetInputData(USER, "10.50", "100000.01"));
    edited.assertSuccess();
    assertEquals(new BigDecimal("100000.01"), reloaded.getWallet(USER).getBalance());
    assertEquals(new BigDecimal("50000.00"), reloaded.getDailyLimit(USER, TODAY));
    assertEquals(new BigDecimal("10.50"), reloaded.getDailyLimit(USER, TODAY.plusDays(1)));
    assertEquals(2, reloaded.getTransactions(USER).size());
  }

  private static InMemoryUserDataAccessObject signedInUser() {
    InMemoryUserDataAccessObject users = new InMemoryUserDataAccessObject();
    users.setCurrentUsername(USER);
    return users;
  }

  private static void assertRejectedTransaction(String amount) {
    InMemoryTransactionDataAccessObject store =
        new InMemoryTransactionDataAccessObject(signedInUser());
    // Both Income and Expense go through the same validation.
    for (Transaction.Type type : Transaction.Type.values()) {
      Result result = new Result();
      new RecordTransactionInteractor(store, result, CLOCK)
          .execute(new RecordTransactionInputData(amount, type, "Description"));
      result.assertFailure();
      assertTrue(store.getTransactions(USER).isEmpty());
    }
  }

  private static void assertRejectedBudget(String dailyLimit, String balance) {
    InMemorySetBudgetDataAccessObject store = new InMemorySetBudgetDataAccessObject();
    Result result = new Result();
    new SetBudgetInteractor(store, result, CLOCK)
        .execute(new SetBudgetInputData(USER, dailyLimit, balance));
    result.assertFailure();
    assertFalse(store.hasBudget(USER));
    assertNull(store.getWallet(USER));
  }

  private static final class Result
      implements RecordTransactionOutputBoundary, SetBudgetOutputBoundary {
    private int successes;
    private int failures;
    private String error;

    @Override
    public void prepareSuccessView() {
      successes++;
    }

    @Override
    public void prepareSuccessView(SetBudgetOutputData data) {
      successes++;
    }

    @Override
    public void prepareFailView(String message) {
      failures++;
      error = message;
    }

    void assertSuccess() {
      assertEquals(1, successes, error);
      assertEquals(0, failures, error);
    }

    void assertFailure() {
      assertEquals(0, successes);
      assertEquals(1, failures);
      assertNotNull(error);
      assertFalse(error.isBlank());
    }
  }
}
