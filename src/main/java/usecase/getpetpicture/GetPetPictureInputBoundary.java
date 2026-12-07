package usecase.getpetpicture;

/** Defines the operations available to request get pet picture. */
public interface GetPetPictureInputBoundary {

  void execute(GetPetPictureInputData inputData);
}
