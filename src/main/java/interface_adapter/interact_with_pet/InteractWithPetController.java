package interface_adapter.interact_with_pet;

import use_case.interact_with_pet.InteractWithPetInputBoundary;
import use_case.interact_with_pet.InteractWithPetInputData;

/** Converts view requests into interact with pet use-case calls. */
public class InteractWithPetController {

  private final InteractWithPetInputBoundary interactor;

  public InteractWithPetController(InteractWithPetInputBoundary interactor) {
    this.interactor = interactor;
  }

  /** Builds the request data and invokes the interact with pet use case. */
  public void execute(String username) {
    InteractWithPetInputData inputData = new InteractWithPetInputData(username);

    interactor.execute(inputData);
  }
}
