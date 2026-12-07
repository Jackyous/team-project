package usecase.adoptpet;

/** Defines how adopt pet results are delivered to the presentation layer. */
public interface AdoptPetOutputBoundary {

  void prepareSuccessView(AdoptPetOutputData outputData);

  void prepareFailView(String errorMessage);
}
