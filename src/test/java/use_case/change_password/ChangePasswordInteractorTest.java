package use_case.change_password;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import entity.User;
import entity.UserFactory;
import org.junit.jupiter.api.Test;

class ChangePasswordInteractorTest {
  @Test
  void validPasswordUpdatesTheRequestedUserAndReportsSuccess() {
    RecordingRepository repository = new RecordingRepository();
    RecordingPresenter presenter = new RecordingPresenter();
    ChangePasswordInteractor interactor =
        new ChangePasswordInteractor(repository, presenter, new UserFactory());

    interactor.execute(new ChangePasswordInputData("new-password", "Paul"));

    assertEquals(1, repository.updates);
    assertEquals("Paul", repository.saved.getName());
    assertEquals("new-password", repository.saved.getPassword());
    assertNotNull(presenter.success);
    assertEquals("Paul", presenter.success.getUsername());
    assertNull(presenter.error);
  }

  @Test
  void emptyPasswordReportsFailureWithoutChangingTheAccount() {
    RecordingRepository repository = new RecordingRepository();
    RecordingPresenter presenter = new RecordingPresenter();
    ChangePasswordInteractor interactor =
        new ChangePasswordInteractor(repository, presenter, new UserFactory());

    interactor.execute(new ChangePasswordInputData("", "Paul"));

    assertEquals(0, repository.updates);
    assertNull(repository.saved);
    assertNull(presenter.success);
    assertEquals("New password cannot be empty", presenter.error);
  }

  private static final class RecordingRepository implements ChangePasswordUserDataAccessInterface {
    private User saved;
    private int updates;

    @Override
    public void changePassword(User user) {
      saved = user;
      updates++;
    }
  }

  private static final class RecordingPresenter implements ChangePasswordOutputBoundary {
    private ChangePasswordOutputData success;
    private String error;

    @Override
    public void prepareSuccessView(ChangePasswordOutputData output) {
      success = output;
    }

    @Override
    public void prepareFailView(String message) {
      error = message;
    }
  }
}
