package use_case.logout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import data_access.InMemoryUserDataAccessObject;
import entity.User;
import entity.UserFactory;
import org.junit.jupiter.api.Test;

class LogoutInteractorTest {

  @Test
  void successTest() {
    InMemoryUserDataAccessObject userRepository = new InMemoryUserDataAccessObject();

    // For the success test, we need to add Paul to the data access repository before we log in.
    UserFactory factory = new UserFactory();
    User user = factory.create("Paul", "password");
    userRepository.save(user);
    userRepository.setCurrentUsername("Paul");

    // This creates a successPresenter that tests whether the test case is as we expect.
    LogoutOutputBoundary successPresenter =
        new LogoutOutputBoundary() {
          @Override
          public void prepareSuccessView(LogoutOutputData user) {
            assertEquals("Paul", user.getUsername());
            assertNull(userRepository.getCurrentUsername());
          }
        };

    LogoutInputBoundary interactor = new LogoutInteractor(userRepository, successPresenter);
    interactor.execute();
    assertNull(userRepository.getCurrentUsername());
  }
}
