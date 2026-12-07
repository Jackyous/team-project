package use_case.transaction_history;

import entity.Transaction;
import java.util.List;

/** Defines the data operations required for transaction history. */
public interface TransactionHistoryDataAccessInterface {
  String getCurrentUsername();

  /** A snapshot in recording order (oldest recorded first), for this account only. */
  List<Transaction> getTransactions(String username);
}
