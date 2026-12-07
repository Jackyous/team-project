package use_case.load_categories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.junit.jupiter.api.Test;

class LoadCategoriesInteractorTest {
  private String username = "alice";
  private boolean readFails;
  private List<String> shown;
  private String error;

  private final LoadCategoriesDataAccessInterface dao =
      new LoadCategoriesDataAccessInterface() {
        @Override
        public String getCurrentUsername() {
          return username;
        }

        @Override
        public List<String> getCategoryNames(String id) {
          if (readFails) {
            throw new IllegalStateException("corrupt");
          }
          return List.of("Food", "Fun");
        }
      };
  private final LoadCategoriesOutputBoundary presenter =
      new LoadCategoriesOutputBoundary() {
        @Override
        public void prepareSuccessView(LoadCategoriesOutputData data) {
          shown = data.getCategoryNames();
        }

        @Override
        public void prepareFailView(String message) {
          error = message;
        }
      };

  private void run() {
    new LoadCategoriesInteractor(dao, presenter).execute();
  }

  @Test
  void passesCategoriesInOrder() {
    run();
    assertEquals(List.of("Food", "Fun"), shown);
    assertNull(error);
  }

  @Test
  void signedOutUserGetsAnError() {
    username = null;
    run();
    assertNull(shown);
    assertNotNull(error);
  }

  @Test
  void unreadableDataGetsAnErrorNotTheCrash() {
    readFails = true;
    run();
    assertNull(shown);
    assertEquals("Could not load your budget categories.", error);
  }
}
