package interfaceadapter.loggedin;

import usecase.changepassword.ChangePasswordOutputBoundary;
import usecase.changepassword.ChangePasswordOutputData;

/** The Presenter for the Change Password Use Case. */
public class ChangePasswordPresenter implements ChangePasswordOutputBoundary {

  private final LoggedInViewModel loggedInViewModel;

  public ChangePasswordPresenter(LoggedInViewModel loggedInViewModel) {
    this.loggedInViewModel = loggedInViewModel;
  }

  @Override
  public void prepareSuccessView(ChangePasswordOutputData outputData) {
    loggedInViewModel.getState().setPassword("");
    loggedInViewModel.getState().setPasswordError(null);
    loggedInViewModel.notifyPasswordChangeUpdate();
  }

  @Override
  public void prepareFailView(String error) {
    loggedInViewModel.getState().setPasswordError(error);
    loggedInViewModel.notifyPasswordChangeUpdate();
  }
}
