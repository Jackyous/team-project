package interface_adapter.google_login;

import use_case.google_login.GoogleLoginInteractor;

/** Converts view requests into google login use-case calls. */
public final class GoogleLoginController {
  private final GoogleLoginInteractor interactor;

  public GoogleLoginController(GoogleLoginInteractor interactor) {
    this.interactor = interactor;
  }

  public void execute() {
    interactor.execute();
  }
}
