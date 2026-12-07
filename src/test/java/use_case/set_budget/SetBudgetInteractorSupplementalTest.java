package use_case.set_budget;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import data_access.InMemorySetBudgetDataAccessObject;
import entity.Budget;
import entity.Wallet;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class SetBudgetInteractorSupplementalTest {
  private final InMemorySetBudgetDataAccessObject store = new InMemorySetBudgetDataAccessObject();
  private final Result result = new Result();
  private final LocalDate today = LocalDate.of(2026, 11, 30);
  private final Clock clock = Clock.fixed(Instant.parse("2026-11-30T12:00:00Z"), ZoneOffset.UTC);

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"  "})
  void missingAccountDoesNotSave(String user) {
    execute(user, "20", "200");
    assertEquals(0, result.successes);
    assertEquals(1, result.failures);
    assertFalse(store.hasBudget(user));
    assertNull(store.getWallet(user));
  }

  @Test
  void initialZeroBalanceCountsAsInitializedOnLaterBudgetChanges() {
    execute("alice", "20", "0");
    final Wallet original = store.getWallet("alice");
    execute("alice", "30", "999");
    assertEquals(2, result.successes);
    assertEquals(0, result.failures);
    assertSame(original, store.getWallet("alice"));
    assertEquals(0, store.getWallet("alice").getBalance().signum());
    assertMoney("20", store.getBudget("alice", today).getLimit());
    assertMoney("30", store.getBudget("alice", today.plusDays(1)).getLimit());
    assertEquals("0", result.output.getBalanceText());
  }

  @Test
  void accountSetupDoesNotModifyAnotherUsersWalletOrBudget() {
    store.saveWallet("bob", new Wallet(new BigDecimal("300")));
    store.saveBudgetEffectiveOn("bob", new Budget(new BigDecimal("40")), today.minusDays(2));
    execute("alice", "20", "200");
    assertEquals(1, result.successes);
    assertMoney("300", store.getWallet("bob").getBalance());
    assertMoney("40", store.getBudget("bob", today).getLimit());
    assertMoney("200", store.getWallet("alice").getBalance());
    assertNull(store.getBudget("alice", today.minusDays(1)));
  }

  @Test
  void editMigratesLegacyBudgetWithoutCreatingYesterdaysEligibility() {
    store.saveBudget("alice", new Budget(new BigDecimal("20")));
    store.saveWallet("alice", new Wallet(new BigDecimal("200")));
    execute("alice", "30", "");
    assertEquals(1, result.successes);
    assertEquals(0, result.failures);
    assertNull(store.getBudget("alice", today.minusDays(1)));
    assertMoney("20", store.getBudget("alice", today).getLimit());
    assertMoney("30", store.getBudget("alice", today.plusDays(1)).getLimit());
    assertMoney("200", store.getWallet("alice").getBalance());
  }

  private void execute(String user, String budget, String balance) {
    new SetBudgetInteractor(store, result, clock)
        .execute(new SetBudgetInputData(user, budget, balance));
  }

  private static void assertMoney(String expected, BigDecimal actual) {
    assertEquals(0, new BigDecimal(expected).compareTo(actual));
  }

  private static class Result implements SetBudgetOutputBoundary {
    int successes;
    int failures;
    SetBudgetOutputData output;

    @Override
    public void prepareSuccessView(SetBudgetOutputData data) {
      successes++;
      output = data;
    }

    @Override
    public void prepareFailView(String error) {
      failures++;
      assertNotNull(error);
    }
  }
}
