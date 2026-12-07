package interface_adapter.purchase_pet_item;

import use_case.purchase_pet_item.PurchasePetItemInputBoundary;
import use_case.purchase_pet_item.PurchasePetItemInputData;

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
