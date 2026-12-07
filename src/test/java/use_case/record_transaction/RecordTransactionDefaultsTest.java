package use_case.record_transaction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Transaction;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class RecordTransactionDefaultsTest {
  private final List<Transaction> saved = new ArrayList<>();
  private final List<String> errors = new ArrayList<>();

  // Deliberately does NOT override getCategoryNames, so the default is used.
  private final RecordTransactionDataAccessInterface plainStore =
      new RecordTransactionDataAccessInterface() {
        @Override
        public String getCurrentUsername() {
          return "alice";
        }

        @Override
        public void save(String id, Transaction t) {
          saved.add(t);
        }
      };

  private final RecordTransactionOutputBoundary presenter =
      new RecordTransactionOutputBoundary() {
        @Override
        public void prepareSuccessView() {}

        @Override
        public void prepareFailView(String message) {
          errors.add(message);
        }
      };

  @Test
  void defaultCategoryListIsEmpty() {
    assertTrue(plainStore.getCategoryNames("alice").isEmpty());
  }

  @Test
  void expenseWithTheCategoryIsRejectedWhenTheStoreHasNoCategories() {
    new RecordTransactionInteractor(
            plainStore,
            presenter,
            Clock.fixed(Instant.parse("2026-12-07T12:00:00Z"), ZoneOffset.UTC))
        .execute(new RecordTransactionInputData("5", Transaction.Type.EXPENSE, "Lunch", "Food"));
    assertTrue(saved.isEmpty());
    assertEquals(1, errors.size());
  }

  @Test
  void twoArgumentInputDataHasNoDescriptionOrCategory() {
    RecordTransactionInputData input =
        new RecordTransactionInputData("5", Transaction.Type.EXPENSE);
    assertEquals("", input.getDescription());
    assertEquals("", input.getCategory());
  }
}
