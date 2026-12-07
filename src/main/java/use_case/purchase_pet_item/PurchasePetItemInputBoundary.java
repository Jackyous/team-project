package use_case.purchase_pet_item;

/** Defines the operations available to request purchase pet item. */
public interface PurchasePetItemInputBoundary {
  void execute(PurchasePetItemInputData inputData);
}
