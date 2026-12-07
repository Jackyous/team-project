package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class EntityValidationTest {
  @Test
  void walletRejectsNullBalance() {
    assertThrows(IllegalArgumentException.class, () -> new Wallet(null));
  }

  @Test
  void categoryRejectsNullBlankAndTooLongNames() {
    BigDecimal ten = BigDecimal.TEN;
    assertThrows(IllegalArgumentException.class, () -> new BudgetCategory(null, ten));
    assertThrows(IllegalArgumentException.class, () -> new BudgetCategory("  ", ten));
    assertThrows(
        IllegalArgumentException.class,
        () -> new BudgetCategory("x".repeat(BudgetCategory.MAX_NAME_LENGTH + 1), ten));
    assertEquals(
        BudgetCategory.MAX_NAME_LENGTH,
        new BudgetCategory("x".repeat(BudgetCategory.MAX_NAME_LENGTH), ten).getName().length());
  }

  @Test
  void budgetRejectsMoreThanTheMaximumNumberOfCategories() {
    List<BudgetCategory> tooMany = new ArrayList<>();
    for (int i = 0; i <= Budget.MAX_CATEGORIES; i++) {
      tooMany.add(new BudgetCategory("Category " + i, BigDecimal.ONE));
    }
    assertThrows(IllegalArgumentException.class, () -> new Budget(new BigDecimal("1000"), tooMany));
  }

  @Test
  void transactionDefaultsItsDateAndRejectsBadInput() {
    assertNotNull(new Transaction(BigDecimal.ONE, Transaction.Type.EXPENSE).getDate());
    assertThrows(
        IllegalArgumentException.class,
        () -> new Transaction(null, Transaction.Type.EXPENSE, LocalDate.of(2026, 12, 7)));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new Transaction(BigDecimal.ZERO, Transaction.Type.EXPENSE, LocalDate.of(2026, 12, 7)));
    assertThrows(
        IllegalArgumentException.class,
        () -> new Transaction(BigDecimal.ONE, Transaction.Type.EXPENSE, null));
  }
}
