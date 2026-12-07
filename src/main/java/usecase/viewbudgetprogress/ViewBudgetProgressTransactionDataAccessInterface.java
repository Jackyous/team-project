package usecase.viewbudgetprogress;

import entity.Transaction;
import java.util.List;

/** Defines the data operations required for view budget progress transaction. */
public interface ViewBudgetProgressTransactionDataAccessInterface {
  String getCurrentUsername();

  List<Transaction> getTransactions(String username);
}
