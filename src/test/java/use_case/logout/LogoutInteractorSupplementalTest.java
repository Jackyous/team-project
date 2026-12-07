package use_case.logout;

import data_access.InMemoryUserDataAccessObject;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LogoutInteractorSupplementalTest {
    @Test
    void repeatedLogoutLeavesSessionClearedAndReportsPreviousAccountOnlyOnce() {
        InMemoryUserDataAccessObject repository = new InMemoryUserDataAccessObject();
        repository.setCurrentUsername("Paul");
        List<LogoutOutputData> outputs = new ArrayList<>();
        LogoutInteractor interactor = new LogoutInteractor(repository, output -> {
            assertNull(repository.getCurrentUsername(), "Clear session before presenting logout");
            outputs.add(output);
        });

        interactor.execute();
        interactor.execute();

        assertEquals(2, outputs.size());
        assertEquals("Paul", outputs.get(0).getUsername());
        assertNull(outputs.get(1).getUsername());
        assertNull(repository.getCurrentUsername());
    }
}
