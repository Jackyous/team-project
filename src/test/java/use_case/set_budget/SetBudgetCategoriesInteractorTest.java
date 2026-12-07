package use_case.set_budget;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.InMemorySetBudgetDataAccessObject;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;

class SetBudgetCategoriesInteractorTest {
  private final InMemorySetBudgetDataAccessObject store = new InMemorySetBudgetDataAccessObject();
  private final Clock clock = Clock.fixed(Instant.parse("2026-11-30T12:00:00Z"), ZoneOffset.UTC);
  private int successes;
  private String error;

  private final SetBudgetOutputBoundary presenter =
      new SetBudgetOutputBoundary() {
        @Override
        public void prepareSuccessView(SetBudgetOutputData data) {
          successes++;
        }

        @Override
        public void prepareFailView(String message) {
          error = message;
        }
      };

  private void execute(String limit, SetBudgetCategoryInput... rows) {
    new SetBudgetInteractor(store, presenter, clock)
        .execute(new SetBudgetInputData("alice", limit, "200", List.of(rows)));
  }

  @Test
  void savesCategoriesInOrderAndSkipsEmptyRows() {
    execute(
        "100",
        new SetBudgetCategoryInput("Food", "30"),
        new SetBudgetCategoryInput("", ""),
        new SetBudgetCategoryInput(null, null),
        new SetBudgetCategoryInput(" Fun ", "20"));
    assertEquals(1, successes);
    assertNull(error);
    assertEquals(2, store.getCategories("alice").size());
    assertEquals("Food", store.getCategories("alice").get(0).getName());
    assertEquals("Fun", store.getCategories("alice").get(1).getName());
  }

  @Test
  void rowWithOnlyTheNameIsRejected() {
    execute("100", new SetBudgetCategoryInput("Food", ""));
    assertEquals("Each category needs both a name and an amount.", error);
    assertEquals(0, successes);
    assertFalse(store.hasBudget("alice"));
  }

  @Test
  void rowWithOnlyAnAmountIsRejected() {
    execute("100", new SetBudgetCategoryInput("  ", "10"));
    assertEquals("Each category needs both a name and an amount.", error);
    assertEquals(0, successes);
  }

  @Test
  void badCategoryAmountNamesTheCategory() {
    execute("100", new SetBudgetCategoryInput("Food", "abc"));
    assertNotNull(error);
    assertTrue(error.startsWith("Amount for Food"));
    assertEquals(0, successes);
  }

  @Test
  void categoriesTotallingMoreThanTheLimitAreRejectedAndNothingIsSaved() {
    execute(
        "100", new SetBudgetCategoryInput("Food", "80"), new SetBudgetCategoryInput("Fun", "30"));
    assertNotNull(error);
    assertTrue(error.contains("cannot add up"));
    assertEquals(0, successes);
    assertFalse(store.hasBudget("alice"));
    assertNull(store.getWallet("alice"));
  }
}
