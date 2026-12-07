package interfaceadapter.usepetitem;

import usecase.usepetitem.UsePetItemInputBoundary;
import usecase.usepetitem.UsePetItemInputData;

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
