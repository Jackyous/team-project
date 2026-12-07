package usecase.transactionhistory;

/** Defines how transaction history results are delivered to the presentation layer. */
public interface TransactionHistoryOutputBoundary {
  void prepareSuccessView(TransactionHistoryOutputData data);

  void prepareFailView(String error);
}
