package usecase.interactwithpet;

/** Defines how interact with pet results are delivered to the presentation layer. */
public interface InteractWithPetOutputBoundary {
  void prepareAdoptionView(String username);

  void prepareInteractionView(InteractWithPetOutputData outputData);

  void prepareFailView(String errorMessage);
}
