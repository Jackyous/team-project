package dataaccess;

import entity.Transaction;
import java.io.IOException;
import java.util.List;
import usecase.login.LoginUserDataAccessInterface;
import usecase.recordtransaction.RecordTransactionDataAccessInterface;
import usecase.transactionhistory.TransactionHistoryDataAccessInterface;
import usecase.viewbudgetprogress.ViewBudgetProgressTransactionDataAccessInterface;

/** Adapter sharing the same financial store as budgets and rewards. */
public class FileTransactionDataAccessObject
    implements RecordTransactionDataAccessInterface,
        ViewBudgetProgressTransactionDataAccessInterface,
        TransactionHistoryDataAccessInterface {
  private final LoginUserDataAccessInterface users;
  private final FileBudgetDataAccessObject store;

  public FileTransactionDataAccessObject(
      LoginUserDataAccessInterface users, FileBudgetDataAccessObject store) {
    this.users = users;
    this.store = store;
  }

  @Override
  public String getCurrentUsername() {
    return users.getCurrentUsername();
  }

  @Override
  public void save(String userId, Transaction transaction) throws IOException {
    store.recordTransaction(userId, transaction);
  }

  @Override
  public List<Transaction> getTransactions(String userId) {
    try {
      return store.getTransactions(userId);
    } catch (RuntimeException exception) {
      throw new IllegalStateException("Could not read saved transactions.", exception);
    }
  }
}
