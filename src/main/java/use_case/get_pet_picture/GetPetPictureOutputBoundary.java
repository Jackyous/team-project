package use_case.get_pet_picture;

/** Defines how get pet picture results are delivered to the presentation layer. */
public interface GetPetPictureOutputBoundary {

  void prepareSuccessView(String imageUrl);

  void prepareFailView(String errorMessage);
}
