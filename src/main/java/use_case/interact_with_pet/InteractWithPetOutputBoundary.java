package use_case.interact_with_pet;

/** Defines how interact with pet results are delivered to the presentation layer. */
public interface InteractWithPetOutputBoundary {
  void prepareAdoptionView(String username);

  void prepareInteractionView(InteractWithPetOutputData outputData);

  void prepareFailView(String errorMessage);
}
