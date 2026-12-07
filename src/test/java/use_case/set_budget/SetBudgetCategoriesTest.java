package use_case.set_budget;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.InMemorySetBudgetDataAccessObject;
import entity.Budget;
import entity.Wallet;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class SetBudgetCategoriesTest {
  private final InMemorySetBudgetDataAccessObject store = new InMemorySetBudgetDataAccessObject();
  private final Output output = new Output();
  private final LocalDate today = LocalDate.of(2026, 12, 7);
  private final Clock clock =
      Clock.fixed(Instant.parse("2026-12-07T00:30:00Z"), ZoneId.of("America/Toronto"));

  @Test
  void acceptsValidCategoriesSkipsEmptyRowsAndUsesUtcDate() {
    execute(List.of(row(" Food ", "30.25"), row("", ""), row(null, " "), row("Fun", "19.75")));
    assertEquals(1, output.successes);
    assertNull(output.error);
    Budget saved = store.getBudget("alice", today);
    assertNull(store.getBudget("alice", today.minusDays(1)));
    assertEquals(2, saved.getCategories().size());
    assertEquals("Food", saved.getCategories().get(0).getName());
    assertEquals(new BigDecimal("30.25"), saved.getCategories().get(0).getAllocation());
    assertEquals(0, saved.getUnallocated().signum());
    assertEquals(new BigDecimal("100"), store.getWallet("alice").getBalance());
  }

  @ParameterizedTest
  @CsvSource(
      value = {"NULL|10", " |10", "Food|NULL", "Food| "},
      delimiter = '|',
      nullValues = "NULL")
  void incompleteCategoryDoesNotInitializeAccount(String name, String amount) {
    execute(List.of(row(name, amount)));
    assertEquals("Each category needs both a name and an amount.", output.error);
    assertNoSetup();
  }

  @ParameterizedTest
  @ValueSource(strings = {"0", "-1", "1.234", "1e1", "50000.01", "1,000"})
  void invalidCategoryAmountDoesNotInitializeAccount(String amount) {
    execute(List.of(row("Food", amount)));
    assertNoSetup();
    assertNotNull(output.error);
  }

  @ParameterizedTest
  @ValueSource(strings = {"No category", "uncategorized", "a name that is over thirty characters"})
  void invalidCategoryNameDoesNotInitializeAccount(String name) {
    execute(List.of(row(name, "10")));
    assertNoSetup();
    assertNotNull(output.error);
  }

  @Test
  void duplicateOrOversubscribedCategoriesDoNotInitializeAccount() {
    execute(List.of(row("Food", "10"), row(" food ", "10")));
    assertNoSetup();
    assertTrue(output.error.contains("different"));
    execute(List.of(row("Food", "30"), row("Fun", "20.01")));
    assertNoSetup();
    assertTrue(output.error.contains("cannot add up"));
  }

  @Test
  void categoryCountLimitIsEnforcedAfterEmptyRowsAreRemoved() {
    List<SetBudgetCategoryInput> rows = new ArrayList<>();
    for (int i = 0; i < 11; i++) {
      rows.add(row("Category " + i, "1"));
    }
    execute(rows);
    assertNoSetup();
    rows.remove(10);
    rows.add(row("", ""));
    execute(rows);
    assertEquals(1, output.successes);
    assertEquals(10, store.getBudget("alice", today).getCategories().size());
  }

  @Test
  void invalidEditPreservesBudgetCategoriesWalletAndPendingChange() {
    execute(List.of(row("Food", "25")));
    execute(List.of(row("Travel", "20")));
    final Budget current = store.getBudget("alice", today);
    final Budget pending = store.getBudget("alice", today.plusDays(1));
    final Wallet wallet = store.getWallet("alice");
    int successes = output.successes;
    execute(List.of(row("Food", "30"), row("Fun", "21")));
    assertEquals(successes, output.successes);
    assertNotNull(output.error);
    assertSame(current, store.getBudget("alice", today));
    assertSame(pending, store.getBudget("alice", today.plusDays(1)));
    assertSame(wallet, store.getWallet("alice"));
    assertEquals("Food", current.getCategories().get(0).getName());
    assertEquals("Travel", pending.getCategories().get(0).getName());
  }

  @Test
  void nullCategoriesAreOptionalAndInputListIsSnapshot() {
    execute(null);
    assertTrue(store.getBudget("alice", today).getCategories().isEmpty());
    List<SetBudgetCategoryInput> rows = new ArrayList<>(List.of(row("Food", "10")));
    SetBudgetInputData input = new SetBudgetInputData("alice", "50", "100", rows);
    rows.clear();
    new SetBudgetInteractor(store, output, clock).execute(input);
    assertEquals(
        "Food", store.getBudget("alice", today.plusDays(1)).getCategories().get(0).getName());
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"  "})
  void missingInitialBalanceDoesNotCreateBudget(String balance) {
    new SetBudgetInteractor(store, output, clock)
        .execute(new SetBudgetInputData("alice", "50", balance));
    assertEquals("Please enter your starting balance.", output.error);
    assertNoSetup();
  }

  private void execute(List<SetBudgetCategoryInput> rows) {
    output.error = null;
    new SetBudgetInteractor(store, output, clock)
        .execute(new SetBudgetInputData("alice", "50", "100", rows));
  }

  private void assertNoSetup() {
    assertEquals(0, output.successes);
    assertFalse(store.hasBudget("alice"));
    assertNull(store.getWallet("alice"));
  }

  private static SetBudgetCategoryInput row(String name, String amount) {
    return new SetBudgetCategoryInput(name, amount);
  }

  private static class Output implements SetBudgetOutputBoundary {
    int successes;
    String error;

    @Override
    public void prepareSuccessView(SetBudgetOutputData data) {
      successes++;
    }

    @Override
    public void prepareFailView(String message) {
      error = message;
    }
  }
}
