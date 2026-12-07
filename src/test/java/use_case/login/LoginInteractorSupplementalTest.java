package use_case.login;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import data_access.InMemoryUserDataAccessObject;
import entity.User;
import org.junit.jupiter.api.Test;

class LoginInteractorSupplementalTest {
  @Test
  void authenticationUsesRepositoryPasswordMatcherRatherThanStoredPasswordText() {
    InMemoryUserDataAccessObject repository =
        new InMemoryUserDataAccessObject() {
          @Override
          public boolean passwordMatches(String username, String candidate) {
            return "Paul".equals(username) && "correct-password".equals(candidate);
          }
        };
    repository.save(new User("Paul", "opaque-stored-password-hash"));
    RecordingPresenter presenter = new RecordingPresenter();

    new LoginInteractor(repository, presenter)
        .execute(new LoginInputData("Paul", "correct-password"));

    assertNotNull(presenter.success);
    assertEquals("Paul", presenter.success.getUsername());
    assertEquals("Paul", repository.getCurrentUsername());
    assertNull(presenter.error);
  }

  @Test
  void wrongPasswordDoesNotReplaceAnExistingSession() {
    InMemoryUserDataAccessObject repository = new InMemoryUserDataAccessObject();
    repository.save(new User("Paul", "correct-password"));
    repository.setCurrentUsername("existing-session");
    RecordingPresenter presenter = new RecordingPresenter();

    new LoginInteractor(repository, presenter)
        .execute(new LoginInputData("Paul", "wrong-password"));

    assertNull(presenter.success);
    assertEquals("Incorrect password for \"Paul\".", presenter.error);
    assertEquals("existing-session", repository.getCurrentUsername());
    assertEquals("correct-password", repository.get("Paul").getPassword());
  }

  @Test
  void unknownAccountReportsFailureWithoutStartingSession() {
    InMemoryUserDataAccessObject repository = new InMemoryUserDataAccessObject();
    RecordingPresenter presenter = new RecordingPresenter();

    new LoginInteractor(repository, presenter).execute(new LoginInputData("missing", "password"));

    assertNull(presenter.success);
    assertEquals("missing: Account does not exist.", presenter.error);
    assertNull(repository.getCurrentUsername());
    assertFalse(repository.existsByName("missing"));
  }

  private static final class RecordingPresenter implements LoginOutputBoundary {
    private LoginOutputData success;
    private String error;

    @Override
    public void prepareSuccessView(LoginOutputData output) {
      success = output;
    }

    @Override
    public void prepareFailView(String message) {
      error = message;
    }
  }
}
