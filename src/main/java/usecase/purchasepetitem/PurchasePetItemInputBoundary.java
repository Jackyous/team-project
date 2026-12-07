package usecase.purchasepetitem;

/** Defines the operations available to request purchase pet item. */
public interface PurchasePetItemInputBoundary {
  void execute(PurchasePetItemInputData inputData);
}
