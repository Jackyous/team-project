package interfaceadapter.openpetshop;

import usecase.openpetshop.OpenPetShopInputBoundary;
import usecase.openpetshop.OpenPetShopInputData;

/** Converts view requests into open pet shop use-case calls. */
public class OpenPetShopController {
  private final OpenPetShopInputBoundary interactor;

  public OpenPetShopController(OpenPetShopInputBoundary interactor) {
    this.interactor = interactor;
  }

  /** Builds the request data and invokes the open pet shop use case. */
  public void execute(String username) {
    OpenPetShopInputData inputData = new OpenPetShopInputData(username);

    interactor.execute(inputData);
  }
}
