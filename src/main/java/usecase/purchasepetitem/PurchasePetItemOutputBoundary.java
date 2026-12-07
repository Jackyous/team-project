package usecase.purchasepetitem;

/** Defines how purchase pet item results are delivered to the presentation layer. */
public interface PurchasePetItemOutputBoundary {
  void prepareSuccessView(PurchasePetItemOutputData outputData);

  void prepareFailView(String errorMessage);
}
