package interfaceadapter.transactionhistory;

import usecase.transactionhistory.TransactionHistoryInputBoundary;

/** Converts view requests into transaction history use-case calls. */
public final class TransactionHistoryController {
  private final TransactionHistoryInputBoundary interactor;

  public TransactionHistoryController(TransactionHistoryInputBoundary interactor) {
    this.interactor = interactor;
  }

  public void execute() {
    interactor.execute();
  }
}
