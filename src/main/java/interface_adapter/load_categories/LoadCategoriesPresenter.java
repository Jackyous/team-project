package interface_adapter.load_categories;

import interface_adapter.record_transaction.RecordTransactionState;
import interface_adapter.record_transaction.RecordTransactionViewModel;
import java.util.List;
import use_case.load_categories.LoadCategoriesOutputBoundary;
import use_case.load_categories.LoadCategoriesOutputData;

/** Updates the transaction form with category choices or a loading error. */
public class LoadCategoriesPresenter implements LoadCategoriesOutputBoundary {
  private final RecordTransactionViewModel recordTransactionViewModel;

  public LoadCategoriesPresenter(RecordTransactionViewModel recordTransactionViewModel) {
    this.recordTransactionViewModel = recordTransactionViewModel;
  }

  @Override
  public void prepareSuccessView(LoadCategoriesOutputData outputData) {
    final RecordTransactionState state = recordTransactionViewModel.getState();
    state.setCategoryNames(outputData.getCategoryNames());
    // Forget a selection that no longer exists.
    if (!state.getCategory().isEmpty() && !state.getCategoryNames().contains(state.getCategory())) {
      state.setCategory("");
    }
    recordTransactionViewModel.notifyStateChanged();
  }

  @Override
  public void prepareFailView(String error) {
    final RecordTransactionState state = recordTransactionViewModel.getState();
    state.setCategoryNames(List.of());
    state.setCategory("");
    state.setError(error);
    recordTransactionViewModel.notifyStateChanged();
  }
}
