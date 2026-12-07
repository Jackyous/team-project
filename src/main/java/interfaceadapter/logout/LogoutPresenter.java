package interfaceadapter.logout;

import interfaceadapter.ViewManagerModel;
import interfaceadapter.loggedin.LoggedInState;
import interfaceadapter.loggedin.LoggedInViewModel;
import interfaceadapter.login.LoginState;
import interfaceadapter.login.LoginViewModel;
import usecase.logout.LogoutOutputBoundary;
import usecase.logout.LogoutOutputData;

/** The Presenter for the Logout Use Case. */
public class LogoutPresenter implements LogoutOutputBoundary {

  private final LoggedInViewModel loggedInViewModel;
  private final ViewManagerModel viewManagerModel;
  private final LoginViewModel loginViewModel;

  /** Connects the view models updated by this presenter. */
  public LogoutPresenter(
      ViewManagerModel viewManagerModel,
      LoggedInViewModel loggedInViewModel,
      LoginViewModel loginViewModel) {
    this.viewManagerModel = viewManagerModel;
    this.loggedInViewModel = loggedInViewModel;
    this.loginViewModel = loginViewModel;
  }

  @Override
  public void prepareSuccessView(LogoutOutputData response) {
    loggedInViewModel.setState(new LoggedInState());
    loggedInViewModel.notifyStateChanged();
    loginViewModel.setState(new LoginState());
    loginViewModel.notifyStateChanged();
    viewManagerModel.setState(LoginViewModel.VIEW_NAME);
    viewManagerModel.notifyViewChanged();
  }
}
