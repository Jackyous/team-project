package interface_adapter.transaction_history;

import entity.TransactionDescription;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import use_case.transaction_history.TransactionHistoryOutputBoundary;
import use_case.transaction_history.TransactionHistoryOutputData;

/** Converts transaction history results into state for the view. */
public final class TransactionHistoryPresenter implements TransactionHistoryOutputBoundary {
  private final TransactionHistoryViewModel viewModel;

  public TransactionHistoryPresenter(TransactionHistoryViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(TransactionHistoryOutputData data) {
    List<TransactionHistoryState.Row> rows = new ArrayList<>();
    for (TransactionHistoryOutputData.Entry entry : data.getEntries()) {
      String description = entry.getDescription();
      if (TransactionDescription.normalize(description).isEmpty()) {
        description = "No description";
      }
      rows.add(
          new TransactionHistoryState.Row(
              description,
              entry.getType(),
              "$" + entry.getAmount().setScale(2, RoundingMode.HALF_UP).toPlainString()));
    }
    viewModel.setState(
        new TransactionHistoryState(
            data.getFromDate() + " to " + data.getToDate() + " (UTC)",
            rows,
            rows.isEmpty() ? "No transactions recorded yet" : "",
            false));
    viewModel.notifyStateChanged();
  }

  @Override
  public void prepareFailView(String error) {
    viewModel.setState(new TransactionHistoryState("", List.of(), error, true));
    viewModel.notifyStateChanged();
  }
}
