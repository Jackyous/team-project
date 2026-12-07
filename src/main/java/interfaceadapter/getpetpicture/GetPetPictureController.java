package interfaceadapter.getpetpicture;

import usecase.getpetpicture.GetPetPictureInputBoundary;
import usecase.getpetpicture.GetPetPictureInputData;

/** Converts view requests into get pet picture use-case calls. */
public class GetPetPictureController {

  private final GetPetPictureInputBoundary interactor;

  public GetPetPictureController(GetPetPictureInputBoundary interactor) {
    this.interactor = interactor;
  }

  /** Builds the request data and invokes the get pet picture use case. */
  public void execute(String species) {
    GetPetPictureInputData inputData = new GetPetPictureInputData(species);

    interactor.execute(inputData);
  }
}
