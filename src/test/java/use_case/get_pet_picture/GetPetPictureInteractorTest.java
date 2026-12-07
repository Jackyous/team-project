package use_case.get_pet_picture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class GetPetPictureInteractorTest {
  @ParameterizedTest
  @ValueSource(strings = {"DOG", "CAT"})
  void supportedSpeciesLoadsAndPresentsImageUrl(String species) {
    RecordingPresenter presenter = new RecordingPresenter();
    int[] calls = {0};
    GetPetPictureInteractor interactor =
        new GetPetPictureInteractor(
            requested -> {
              calls[0]++;
              assertEquals(species, requested);
              return "https://example.test/pet.png";
            },
            presenter);

    interactor.execute(new GetPetPictureInputData(species));

    assertEquals(1, calls[0]);
    assertEquals("https://example.test/pet.png", presenter.url);
    assertEquals(1, presenter.successes);
    assertEquals(0, presenter.failures);
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {" ", "BIRD", "dog"})
  void unsupportedSpeciesFailsWithoutCallingImageService(String species) {
    RecordingPresenter presenter = new RecordingPresenter();
    new GetPetPictureInteractor(
            requested -> {
              fail("Invalid species must not call the image service");
              return null;
            },
            presenter)
        .execute(new GetPetPictureInputData(species));

    assertEquals("Please choose DOG or CAT.", presenter.error);
    assertEquals(0, presenter.successes);
    assertEquals(1, presenter.failures);
  }

  @Test
  void imageServiceFailureIsReportedWithoutPresentingAnImage() {
    RecordingPresenter presenter = new RecordingPresenter();
    new GetPetPictureInteractor(
            species -> {
              throw new IOException("network unavailable");
            },
            presenter)
        .execute(new GetPetPictureInputData("CAT"));

    assertEquals("Could not load a pet picture. Please try again.", presenter.error);
    assertNull(presenter.url);
    assertEquals(0, presenter.successes);
    assertEquals(1, presenter.failures);
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {" ", "\t\n"})
  void emptyServiceResponseDoesNotCountAsSuccess(String imageUrl) {
    RecordingPresenter presenter = new RecordingPresenter();
    new GetPetPictureInteractor(species -> imageUrl, presenter)
        .execute(new GetPetPictureInputData("DOG"));

    assertEquals("No picture was returned. Please try again.", presenter.error);
    assertEquals(0, presenter.successes);
    assertEquals(1, presenter.failures);
  }

  private static final class RecordingPresenter implements GetPetPictureOutputBoundary {
    private String url;
    private String error;
    private int successes;
    private int failures;

    @Override
    public void prepareSuccessView(String imageUrl) {
      url = imageUrl;
      successes++;
    }

    @Override
    public void prepareFailView(String message) {
      error = message;
      failures++;
    }
  }
}
