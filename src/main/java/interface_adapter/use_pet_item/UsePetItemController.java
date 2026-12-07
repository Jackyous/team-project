package interface_adapter.use_pet_item;

import use_case.use_pet_item.UsePetItemInputBoundary;
import use_case.use_pet_item.UsePetItemInputData;

/** Converts view requests into use pet item use-case calls. */
public class UsePetItemController {
  private final UsePetItemInputBoundary interactor;

  public UsePetItemController(UsePetItemInputBoundary interactor) {
    this.interactor = interactor;
  }

  /** Builds the request data and invokes the use pet item use case. */
  public void execute(String username, String itemId) {
    UsePetItemInputData inputData = new UsePetItemInputData(username, itemId);

    interactor.execute(inputData);
  }
}
