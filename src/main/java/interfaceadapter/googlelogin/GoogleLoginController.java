package interfaceadapter.googlelogin;

import usecase.googlelogin.GoogleLoginInteractor;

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
