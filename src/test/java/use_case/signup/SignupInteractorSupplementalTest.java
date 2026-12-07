package use_case.signup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import data_access.InMemoryUserDataAccessObject;
import entity.User;
import entity.UserFactory;
import org.junit.jupiter.api.Test;

class SignupInteractorSupplementalTest {
  @Test
  void emptyPasswordDoesNotCreateAnAccount() {
    assertRejected(new SignupInputData("Paul", "", ""), "Password cannot be empty");
  }

  @Test
  void emptyUsernameDoesNotCreateAnAccount() {
    assertRejected(new SignupInputData("", "password", "password"), "Username cannot be empty");
  }

  @Test
  void reservedGooglePrefixCannotCreateTheLocalAccount() {
    assertRejected(
        new SignupInputData("google:123", "password", "password"),
        "Choose a username that does not start with google:.");
  }

  @Test
  void existingAccountIsNotOverwritten() {
    InMemoryUserDataAccessObject repository = new InMemoryUserDataAccessObject();
    repository.save(new User("Paul", "original"));
    RecordingPresenter presenter = new RecordingPresenter();

    new SignupInteractor(repository, presenter, new UserFactory())
        .execute(new SignupInputData("Paul", "replacement", "replacement"));

    assertEquals("Username already exists.", presenter.error);
    assertNull(presenter.success);
    assertEquals("original", repository.get("Paul").getPassword());
  }

  @Test
  void switchToLoginDelegatesNavigationWithoutCreatingAnAccount() {
    InMemoryUserDataAccessObject repository = new InMemoryUserDataAccessObject();
    RecordingPresenter presenter = new RecordingPresenter();

    new SignupInteractor(repository, presenter, new UserFactory()).switchToLoginView();

    assertEquals(1, presenter.loginNavigations);
    assertNull(presenter.success);
    assertNull(presenter.error);
    assertNull(repository.getCurrentUsername());
  }

  private void assertRejected(SignupInputData input, String expectedError) {
    InMemoryUserDataAccessObject repository = new InMemoryUserDataAccessObject();
    RecordingPresenter presenter = new RecordingPresenter();
    new SignupInteractor(repository, presenter, new UserFactory()).execute(input);
    assertEquals(expectedError, presenter.error);
    assertNull(presenter.success);
    assertFalse(repository.existsByName(input.getUsername()));
    assertNull(repository.getCurrentUsername());
  }

  private static final class RecordingPresenter implements SignupOutputBoundary {
    private SignupOutputData success;
    private String error;
    private int loginNavigations;

    @Override
    public void prepareSuccessView(SignupOutputData output) {
      success = output;
    }

    @Override
    public void prepareFailView(String message) {
      error = message;
    }

    @Override
    public void switchToLoginView() {
      loginNavigations++;
    }
  }
}
