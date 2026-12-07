package interface_adapter.get_pet_picture;

import use_case.get_pet_picture.GetPetPictureInputBoundary;
import use_case.get_pet_picture.GetPetPictureInputData;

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
