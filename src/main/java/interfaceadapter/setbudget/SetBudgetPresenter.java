package interfaceadapter.setbudget;

import interfaceadapter.ViewManagerModel;
import interfaceadapter.loggedin.LoggedInViewModel;
import usecase.setbudget.SetBudgetOutputBoundary;
import usecase.setbudget.SetBudgetOutputData;

/** The Presenter for the Set Budget use case. */
public class SetBudgetPresenter implements SetBudgetOutputBoundary {
  private final ViewManagerModel viewManagerModel;
  private final SetBudgetViewModel setBudgetViewModel;
  private final LoggedInViewModel loggedInViewModel;

  /** Connects the view models updated by this presenter. */
  public SetBudgetPresenter(
      ViewManagerModel viewManagerModel,
      SetBudgetViewModel setBudgetViewModel,
      LoggedInViewModel loggedInViewModel) {
    this.viewManagerModel = viewManagerModel;
    this.setBudgetViewModel = setBudgetViewModel;
    this.loggedInViewModel = loggedInViewModel;
  }

  @Override
  public void prepareSuccessView(SetBudgetOutputData outputData) {
    final SetBudgetState state = setBudgetViewModel.getState();
    state.setDailyLimit(outputData.getDailyLimitText());
    state.setBalanceInitialized(true);
    state.setBalance("");
    state.setErrorMessage("");
    state.setSuccessMessage("Budget saved.");
    setBudgetViewModel.notifyStateChanged();
  }

  @Override
  public void prepareFailView(String error) {
    final SetBudgetState state = setBudgetViewModel.getState();
    state.setErrorMessage(error);
    state.setSuccessMessage("");
    setBudgetViewModel.notifyStateChanged();
  }
}
