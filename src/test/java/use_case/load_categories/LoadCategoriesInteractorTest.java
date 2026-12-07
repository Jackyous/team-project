package use_case.load_categories;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LoadCategoriesInteractorTest {
    private String username = "alice";
    private boolean readFails;
    private List<String> shown;
    private String error;

    private final LoadCategoriesDataAccessInterface dao = new LoadCategoriesDataAccessInterface() {
        @Override public String getCurrentUsername() { return username; }
        @Override public List<String> getCategoryNames(String id) {
            if (readFails) { throw new IllegalStateException("corrupt"); }
            return List.of("Food", "Fun");
        }
    };
    private final LoadCategoriesOutputBoundary presenter = new LoadCategoriesOutputBoundary() {
        @Override public void prepareSuccessView(LoadCategoriesOutputData data) { shown = data.getCategoryNames(); }
        @Override public void prepareFailView(String message) { error = message; }
    };

    private void run() {
        new LoadCategoriesInteractor(dao, presenter).execute();
    }

    @Test void passesCategoriesInOrder() {
        run();
        assertEquals(List.of("Food", "Fun"), shown);
        assertNull(error);
    }

    @Test void signedOutUserGetsAnError() {
        username = null;
        run();
        assertNull(shown);
        assertNotNull(error);
    }

    @Test void unreadableDataGetsAnErrorNotACrash() {
        readFails = true;
        run();
        assertNull(shown);
        assertEquals("Could not load your budget categories.", error);
    }
}