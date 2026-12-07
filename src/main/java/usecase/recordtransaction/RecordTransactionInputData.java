package usecase.recordtransaction;

import entity.Transaction;

/** Input for recording a transaction. */
public class RecordTransactionInputData {

  private final String amount;
  private final Transaction.Type type;
  private final String description;

  public RecordTransactionInputData(String amount, Transaction.Type type) {
    this(amount, type, "");
  }

  /** Creates a record transaction input data value from the supplied fields. */
  public RecordTransactionInputData(String amount, Transaction.Type type, String description) {
    this.amount = amount;
    this.type = type;
    this.description = description;
  }

  public String getDescription() {
    return description;
  }

  public String getAmount() {
    return amount;
  }

  public Transaction.Type getType() {
    return type;
  }
}
