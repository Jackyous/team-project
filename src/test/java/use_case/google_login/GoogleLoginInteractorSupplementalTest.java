package use_case.google_login;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.InMemoryUserDataAccessObject;
import entity.User;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;

class GoogleLoginInteractorSupplementalTest {
  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {" ", "\t"})
  void missingGoogleSubjectCannotStartSession(String subject) {
    InMemoryUserDataAccessObject repository = new InMemoryUserDataAccessObject();
    RecordingPresenter presenter = new RecordingPresenter();

    new GoogleLoginInteractor(() -> subject, repository, presenter).execute();

    assertEquals("Google did not return an account ID.", presenter.error);
    assertNull(presenter.success);
    assertNull(repository.getCurrentUsername());
  }

  @Test
  void localAccountCollisionIsRejectedWithoutChangingSessionOrPassword() {
    InMemoryUserDataAccessObject repository = new InMemoryUserDataAccessObject();
    repository.save(new User("google:123", "local-password"));
    repository.setCurrentUsername("existing-session");
    RecordingPresenter presenter = new RecordingPresenter();

    new GoogleLoginInteractor(() -> "123", repository, presenter).execute();

    assertEquals(
        "This Google account ID conflicts with an existing local account.", presenter.error);
    assertNull(presenter.success);
    assertEquals("existing-session", repository.getCurrentUsername());
    assertEquals("local-password", repository.get("google:123").getPassword());
  }

  @Test
  void providerFailureIsPresentedWithoutReplacingTheSession() {
    InMemoryUserDataAccessObject repository = new InMemoryUserDataAccessObject();
    repository.setCurrentUsername("existing-session");
    RecordingPresenter presenter = new RecordingPresenter();

    new GoogleLoginInteractor(
            () -> {
              throw new IOException("Provider unavailable");
            },
            repository,
            presenter)
        .execute();

    assertEquals("Provider unavailable", presenter.error);
    assertNull(presenter.success);
    assertEquals("existing-session", repository.getCurrentUsername());
  }

  @Test
  void interruptionRestoresTheInterruptFlagAndDoesNotSignIn() {
    InMemoryUserDataAccessObject repository = new InMemoryUserDataAccessObject();
    RecordingPresenter presenter = new RecordingPresenter();
    try {
      new GoogleLoginInteractor(
              () -> {
                throw new InterruptedException("cancelled");
              },
              repository,
              presenter)
          .execute();

      assertTrue(Thread.currentThread().isInterrupted());
      assertEquals("Google sign-in was interrupted.", presenter.error);
      assertNull(presenter.success);
      assertNull(repository.getCurrentUsername());
    } finally {
      // Do not leak the simulated cancellation into later JUnit tests.
      Thread.interrupted();
    }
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
