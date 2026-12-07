package usecase.recordtransaction;

/** Entry point for the Record Transaction Use Case. */
public interface RecordTransactionInputBoundary {

  void execute(RecordTransactionInputData inputData);
}
