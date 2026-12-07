package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class BudgetTest {

  private static BudgetCategory category(String name, String amount) {
    return new BudgetCategory(name, new BigDecimal(amount));
  }

  @Test
  void noCategoriesIsAllowed() {
    Budget budget = new Budget(new BigDecimal("50"));
    assertTrue(budget.getCategories().isEmpty());
    assertEquals(0, new BigDecimal("50").compareTo(budget.getUnallocated()));
  }

  @Test
  void totalMayEqualTheLimit() {
    Budget budget =
        new Budget(new BigDecimal("50"), List.of(category("Food", "30"), category("Fun", "20")));
    assertEquals(2, budget.getCategories().size());
    assertEquals(0, BigDecimal.ZERO.compareTo(budget.getUnallocated()));
  }

  @Test
  void totalOverTheLimitIsRejected() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new Budget(
                new BigDecimal("50"), List.of(category("Food", "30"), category("Fun", "30"))));
  }

  @Test
  void duplicateNamesIgnoringCaseAreRejected() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new Budget(
                new BigDecimal("50"), List.of(category("Food", "10"), category("food", "10"))));
  }

  @Test
  void reservedNameIsRejected() {
    assertThrows(IllegalArgumentException.class, () -> category("No category", "5"));
  }

  @Test
  void nonPositiveAmountIsRejected() {
    assertThrows(IllegalArgumentException.class, () -> category("Food", "0"));
  }
}
