package interfaceadapter.recordtransaction;

import entity.Transaction;
import usecase.recordtransaction.RecordTransactionInputBoundary;
import usecase.recordtransaction.RecordTransactionInputData;

/** The controller for the Record Transaction Use Case. */
public class RecordTransactionController {

  private final RecordTransactionInputBoundary recordTransactionInteractor;

  public RecordTransactionController(RecordTransactionInputBoundary recordTransactionInteractor) {
    this.recordTransactionInteractor = recordTransactionInteractor;
  }

  public void execute(String amount, Transaction.Type type) {
    execute(amount, type, "");
  }

  /** Builds the request data and invokes the record transaction use case. */
  public void execute(String amount, Transaction.Type type, String description) {
    final RecordTransactionInputData inputData =
        new RecordTransactionInputData(amount, type, description);

    recordTransactionInteractor.execute(inputData);
  }
}
