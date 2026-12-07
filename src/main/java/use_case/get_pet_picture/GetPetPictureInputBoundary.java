package use_case.get_pet_picture;

/** Defines the operations available to request get pet picture. */
public interface GetPetPictureInputBoundary {

  void execute(GetPetPictureInputData inputData);
}
