package interfaceadapter.interactwithpet;

import usecase.interactwithpet.InteractWithPetInputBoundary;
import usecase.interactwithpet.InteractWithPetInputData;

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
