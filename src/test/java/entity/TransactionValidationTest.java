package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class TransactionValidationTest {
  @Test
  void requiresPositiveAmountTypeAndDate() {
    LocalDate date = LocalDate.of(2026, 12, 7);
    for (BigDecimal invalid : new BigDecimal[] {null, BigDecimal.ZERO, BigDecimal.ONE.negate()}) {
      assertThrows(
          IllegalArgumentException.class,
          () -> new Transaction(invalid, Transaction.Type.EXPENSE, date));
    }
    assertThrows(IllegalArgumentException.class, () -> new Transaction(BigDecimal.ONE, null, date));
    assertThrows(
        IllegalArgumentException.class,
        () -> new Transaction(BigDecimal.ONE, Transaction.Type.EXPENSE, null));
  }

  @Test
  void legacyConstructorUsesUtcAndAllowsMissingDescription() {
    LocalDate before = LocalDate.now(ZoneOffset.UTC);
    Transaction transaction = new Transaction(new BigDecimal("12.50"), Transaction.Type.EXPENSE);
    LocalDate after = LocalDate.now(ZoneOffset.UTC);
    assertTrue(transaction.getDate().equals(before) || transaction.getDate().equals(after));
    assertEquals("", transaction.getDescription());
    assertEquals(
        "",
        new Transaction(BigDecimal.ONE, Transaction.Type.INCOME, before, null).getDescription());
  }
}
