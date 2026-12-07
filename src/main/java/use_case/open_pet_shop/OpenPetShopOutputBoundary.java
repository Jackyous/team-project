package use_case.open_pet_shop;

/** Defines how open pet shop results are delivered to the presentation layer. */
public interface OpenPetShopOutputBoundary {
  void prepareSuccessView(OpenPetShopOutputData outputData);

  void prepareFailView(String errorMessage);
}
