package use_case.record_transaction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.InMemoryTransactionDataAccessObject;
import data_access.InMemoryUserDataAccessObject;
import entity.Transaction;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class RecordTransactionDescriptionTest {
  private final InMemoryUserDataAccessObject users = new InMemoryUserDataAccessObject();
  private final InMemoryTransactionDataAccessObject store =
      new InMemoryTransactionDataAccessObject(users);
  private final Clock clock =
      Clock.fixed(Instant.parse("2026-11-29T00:30:00Z"), ZoneId.of("America/Toronto"));
  private String error;
  private boolean success;
  private final RecordTransactionInteractor interactor =
      new RecordTransactionInteractor(
          store,
          new RecordTransactionOutputBoundary() {
            @Override
            public void prepareSuccessView() {
              success = true;
            }

            @Override
            public void prepareFailView(String message) {
              error = message;
            }
          },
          clock);

  private void record(String amount, String description) {
    users.setCurrentUsername("alice");
    interactor.execute(
        new RecordTransactionInputData(amount, Transaction.Type.EXPENSE, description));
  }

  @Test
  void storesNormalizedDescriptionAndUtcDate() {
    record("12.50", " \n점심  lunch\r\nCoffee 😀  ");
    assertTrue(success);
    assertNull(error);
    Transaction result = store.getTransactions("alice").get(0);
    assertEquals("점심  lunch\nCoffee 😀", result.getDescription());
    assertEquals(LocalDate.of(2026, 11, 29), result.getDate());
    assertEquals(new BigDecimal("12.50"), result.getAmount());
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"  ", "\t\n", "\u00a0"})
  void missingDescriptionDoesNotSave(String description) {
    record("12.50", description);
    assertFalse(success);
    assertNotNull(error);
    assertTrue(store.getTransactions("alice").isEmpty());
  }

  @Test
  void oversizedDescriptionDoesNotSaveAndExactLimitDoes() {
    record("1", "😀".repeat(201));
    assertTrue(store.getTransactions("alice").isEmpty());
    assertNotNull(error);
    record("1", "😀".repeat(200));
    assertTrue(success);
    assertEquals(1, store.getTransactions("alice").size());
  }

  @ParameterizedTest
  @ValueSource(strings = {"0", "-1", "1e2", "1.234", "50000.01", "1,000", "NaN"})
  void descriptionDoesNotBypassExistingAmountRules(String amount) {
    record(amount, "Lunch");
    assertFalse(success);
    assertTrue(store.getTransactions("alice").isEmpty());
    assertNotNull(error);
  }

  @Test
  void upperAmountLimitStillAllowed() {
    record("50000.00", "Equipment");
    assertTrue(success);
  }

  @Test
  void missingSessionCannotSave() {
    interactor.execute(new RecordTransactionInputData("1", Transaction.Type.INCOME, "Gift"));
    assertFalse(success);
    assertNotNull(error);
  }
}
