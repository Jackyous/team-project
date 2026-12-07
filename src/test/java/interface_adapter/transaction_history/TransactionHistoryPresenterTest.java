package interface_adapter.transaction_history;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.transaction_history.TransactionHistoryOutputData;

class TransactionHistoryPresenterTest {
  private final TransactionHistoryViewModel model = new TransactionHistoryViewModel();
  private final TransactionHistoryPresenter presenter = new TransactionHistoryPresenter(model);
  private final LocalDate today = LocalDate.of(2026, 11, 29);

  private void present(List<TransactionHistoryOutputData.Entry> entries) {
    presenter.prepareSuccessView(
        new TransactionHistoryOutputData(today.minusDays(60), today, entries));
  }

  @Test
  void formatsAmountWithoutGroupingOrSpacesAndPreservesPlainDescription() {
    String description = "<html>Salary\n급여 😀 & bonus";
    present(
        List.of(
            new TransactionHistoryOutputData.Entry(description, "INCOME", new BigDecimal("1234.5")),
            new TransactionHistoryOutputData.Entry("Lunch", "EXPENSE", new BigDecimal("1E+3"))));
    assertEquals("2026-09-30 to 2026-11-29 (UTC)", model.getState().getDateRange());
    assertEquals(description, model.getState().getRows().get(0).getDescription());
    assertEquals("$1234.50", model.getState().getRows().get(0).getAmount());
    assertEquals("$1000.00", model.getState().getRows().get(1).getAmount());
    assertFalse(model.getState().getRows().get(0).isExpense());
    assertTrue(model.getState().getRows().get(1).isExpense());
  }

  @Test
  void legacyDescriptionsUseExactPlaceholder() {
    present(
        List.of(
            new TransactionHistoryOutputData.Entry("", "EXPENSE", BigDecimal.ONE),
            new TransactionHistoryOutputData.Entry(null, "INCOME", BigDecimal.ONE),
            new TransactionHistoryOutputData.Entry(" \n", "INCOME", BigDecimal.ONE)));
    for (TransactionHistoryState.Row row : model.getState().getRows()) {
      assertEquals("No description", row.getDescription());
    }
  }

  @Test
  void emptyAndErrorStatesClearPreviousRows() {
    present(List.of(new TransactionHistoryOutputData.Entry("Alice", "EXPENSE", BigDecimal.ONE)));
    presenter.prepareFailView("Please sign in to view transaction history.");
    assertTrue(model.getState().getRows().isEmpty());
    assertEquals("", model.getState().getDateRange());
    assertTrue(model.getState().isError());
    present(List.of());
    assertFalse(model.getState().isError());
    assertEquals("No transactions recorded yet", model.getState().getMessage());
    assertEquals("2026-09-30 to 2026-11-29 (UTC)", model.getState().getDateRange());
  }
}
