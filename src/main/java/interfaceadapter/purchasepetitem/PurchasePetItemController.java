package interfaceadapter.purchasepetitem;

import usecase.purchasepetitem.PurchasePetItemInputBoundary;
import usecase.purchasepetitem.PurchasePetItemInputData;

/** Converts view requests into purchase pet item use-case calls. */
public class PurchasePetItemController {
  private final PurchasePetItemInputBoundary purchaseInteractor;

  public PurchasePetItemController(PurchasePetItemInputBoundary purchaseInteractor) {
    this.purchaseInteractor = purchaseInteractor;
  }

  /** Builds the request data and invokes the purchase pet item use case. */
  public void execute(String username, String itemId) {
    PurchasePetItemInputData inputData = new PurchasePetItemInputData(username, itemId);

    purchaseInteractor.execute(inputData);
  }
}
