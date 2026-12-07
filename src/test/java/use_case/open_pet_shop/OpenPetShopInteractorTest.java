package use_case.open_pet_shop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.io.UncheckedIOException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class OpenPetShopInteractorTest {
  @Test
  void loadsCoinsAndBothItemQuantitiesForTheRequestedUser() {
    RecordingPresenter presenter = new RecordingPresenter();
    OpenPetShopInteractor interactor =
        new OpenPetShopInteractor(
            (username, itemId) -> {
              assertEquals("Paul", username);
              if ("basic_food".equals(itemId)) {
                return 3;
              }
              if ("basic_medicine".equals(itemId)) {
                return 2;
              }
              fail("Unexpected catalog item: " + itemId);
              return -1;
            },
            username -> {
              assertEquals("Paul", username);
              return 75;
            },
            presenter);

    interactor.execute(new OpenPetShopInputData("Paul"));

    assertNotNull(presenter.output);
    assertEquals("Paul", presenter.output.getUsername());
    assertEquals(75, presenter.output.getCoinBalance());
    assertEquals(3, presenter.output.getFoodQuantity());
    assertEquals(2, presenter.output.getMedicineQuantity());
    assertEquals(1, presenter.successes);
    assertEquals(0, presenter.failures);
  }

  @Test
  void accountWithNoCoinsOrItemsStillOpensShop() {
    RecordingPresenter presenter = new RecordingPresenter();
    new OpenPetShopInteractor((user, item) -> 0, user -> 0, presenter)
        .execute(new OpenPetShopInputData("Paul"));

    assertNotNull(presenter.output);
    assertEquals(0, presenter.output.getCoinBalance());
    assertEquals(0, presenter.output.getFoodQuantity());
    assertEquals(0, presenter.output.getMedicineQuantity());
    assertEquals(0, presenter.failures);
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {" ", "\t"})
  void missingUsernameRejectsBeforeAccessingStorage(String username) {
    RecordingPresenter presenter = new RecordingPresenter();
    new OpenPetShopInteractor(
            (user, item) -> {
              fail("Invalid user must not load items");
              return 0;
            },
            user -> {
              fail("Invalid user must not load coins");
              return 0;
            },
            presenter)
        .execute(new OpenPetShopInputData(username));

    assertEquals("Please log in first.", presenter.error);
    assertEquals(0, presenter.successes);
    assertEquals(1, presenter.failures);
  }

  @Test
  void storageValidationFailureIsPresentedWithoutSuccess() {
    RecordingPresenter presenter = new RecordingPresenter();
    new OpenPetShopInteractor(
            (user, item) -> 0,
            user -> {
              throw new IllegalStateException("Account unavailable.");
            },
            presenter)
        .execute(new OpenPetShopInputData("Paul"));

    assertEquals("Account unavailable.", presenter.error);
    assertEquals(0, presenter.successes);
    assertEquals(1, presenter.failures);
  }

  @Test
  void itemStorageFailureShowsRetryMessageWithoutPartialOutput() {
    RecordingPresenter presenter = new RecordingPresenter();
    new OpenPetShopInteractor(
            (user, item) -> {
              throw new UncheckedIOException(new IOException("disk unavailable"));
            },
            user -> 50,
            presenter)
        .execute(new OpenPetShopInputData("Paul"));

    assertEquals("Could not load the shop. Please try again.", presenter.error);
    assertNull(presenter.output);
    assertEquals(0, presenter.successes);
    assertEquals(1, presenter.failures);
  }

  private static final class RecordingPresenter implements OpenPetShopOutputBoundary {
    private OpenPetShopOutputData output;
    private String error;
    private int successes;
    private int failures;

    @Override
    public void prepareSuccessView(OpenPetShopOutputData outputData) {
      output = outputData;
      successes++;
    }

    @Override
    public void prepareFailView(String message) {
      error = message;
      failures++;
    }
  }
}
