package use_case.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class MoneyInputMessagesTest {
  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"  ", "\t"})
  void missingInputIdentifiesTheField(String input) {
    assertEquals(
        "Daily budget is required.",
        assertThrows(
                IllegalArgumentException.class,
                () -> MoneyInputValidator.parsePositive(input, "Daily budget"))
            .getMessage());
    assertEquals(
        "Starting balance is required.",
        assertThrows(
                IllegalArgumentException.class,
                () -> MoneyInputValidator.parseNonNegative(input, "Starting balance"))
            .getMessage());
  }

  @Test
  void distinguishFormatZeroMaximumAndLengthFailures() {
    assertEquals("Amount: use a plain number with up to 2 decimal places.", error("1.234"));
    assertEquals("Amount must be greater than zero.", error("0"));
    assertEquals("Amount must be 50000.00 or less.", error("50000.01"));
    assertEquals("Amount is too long.", error("0".repeat(21)));
    assertEquals(0, MoneyInputValidator.parseNonNegative("0.00", "Starting balance").signum());
  }

  private static String error(String input) {
    return assertThrows(
            IllegalArgumentException.class,
            () -> MoneyInputValidator.parsePositive(input, "Amount"))
        .getMessage();
  }
}
