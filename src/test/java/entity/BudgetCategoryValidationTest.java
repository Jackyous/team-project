package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class BudgetCategoryValidationTest {
  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"  ", "\t"})
  void requiresNonBlankName(String name) {
    assertThrows(IllegalArgumentException.class, () -> new BudgetCategory(name, BigDecimal.ONE));
  }

  @Test
  void nameLengthAppliesAfterStrippingAndComparisonIgnoresCase() {
    BudgetCategory category = new BudgetCategory("  " + "a".repeat(30) + "  ", BigDecimal.ONE);
    assertEquals("a".repeat(30), category.getName());
    assertTrue(category.hasName(" " + "A".repeat(30) + " "));
    assertFalse(category.hasName("Food"));
    assertFalse(category.hasName(null));
    assertThrows(
        IllegalArgumentException.class, () -> new BudgetCategory("a".repeat(31), BigDecimal.ONE));
  }

  @ParameterizedTest
  @ValueSource(strings = {"No category", " NO CATEGORY ", "Uncategorized"})
  void rejectsReservedNames(String name) {
    assertThrows(IllegalArgumentException.class, () -> new BudgetCategory(name, BigDecimal.ONE));
  }

  @Test
  @ResourceLock("java.util.Locale.default")
  void reservedNamesDoNotDependOnComputerLanguage() {
    Locale original = Locale.getDefault();
    Locale display = Locale.getDefault(Locale.Category.DISPLAY);
    Locale format = Locale.getDefault(Locale.Category.FORMAT);
    try {
      Locale.setDefault(Locale.forLanguageTag("tr-TR"));
      assertThrows(
          IllegalArgumentException.class,
          () -> new BudgetCategory("UNCATEGORIZED", BigDecimal.ONE));
    } finally {
      Locale.setDefault(original);
      Locale.setDefault(Locale.Category.DISPLAY, display);
      Locale.setDefault(Locale.Category.FORMAT, format);
    }
  }

  @Test
  void requiresPositiveAllocationAndBudget() {
    for (BigDecimal invalid : new BigDecimal[] {null, BigDecimal.ZERO, BigDecimal.ONE.negate()}) {
      assertThrows(IllegalArgumentException.class, () -> new BudgetCategory("Food", invalid));
      assertThrows(IllegalArgumentException.class, () -> new Budget(invalid));
    }
  }

  @Test
  void acceptsTenCategoriesButRejectsElevenAndCopiesInputList() {
    List<BudgetCategory> categories = new ArrayList<>();
    for (int i = 0; i < 10; i++) {
      categories.add(new BudgetCategory("Category " + i, BigDecimal.ONE));
    }
    Budget budget = new Budget(BigDecimal.TEN, categories);
    assertEquals(10, budget.getCategories().size());
    assertEquals(0, budget.getUnallocated().signum());
    categories.add(new BudgetCategory("Eleventh", BigDecimal.ONE));
    assertThrows(
        IllegalArgumentException.class, () -> new Budget(new BigDecimal("100"), categories));
    categories.clear();
    assertEquals(10, budget.getCategories().size());
    assertThrows(UnsupportedOperationException.class, () -> budget.getCategories().clear());
    assertTrue(new Budget(BigDecimal.TEN, null).getCategories().isEmpty());
  }
}
