package usecase.openpetshop;

/** Defines how open pet shop results are delivered to the presentation layer. */
public interface OpenPetShopOutputBoundary {
  void prepareSuccessView(OpenPetShopOutputData outputData);

  void prepareFailView(String errorMessage);
}
