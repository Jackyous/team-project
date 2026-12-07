package use_case.logout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import data_access.InMemoryUserDataAccessObject;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class LogoutInteractorSupplementalTest {
  @Test
  void repeatedLogoutLeavesSessionClearedAndReportsPreviousAccountOnlyOnce() {
    InMemoryUserDataAccessObject repository = new InMemoryUserDataAccessObject();
    repository.setCurrentUsername("Paul");
    List<LogoutOutputData> outputs = new ArrayList<>();
    LogoutInteractor interactor =
        new LogoutInteractor(
            repository,
            output -> {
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
