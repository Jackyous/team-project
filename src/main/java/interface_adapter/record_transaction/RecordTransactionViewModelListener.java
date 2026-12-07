package interface_adapter.record_transaction;

/** Receives notifications when the record transaction view state changes. */
public interface RecordTransactionViewModelListener {

  /** The transaction form state was updated. */
  void stateChanged();
}
