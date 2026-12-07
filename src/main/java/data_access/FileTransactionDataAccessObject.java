package data_access;

import entity.Transaction;
import entity.BudgetCategory;
import use_case.login.LoginUserDataAccessInterface;
import use_case.record_transaction.RecordTransactionDataAccessInterface;
import use_case.view_budget_progress.ViewBudgetProgressTransactionDataAccessInterface;
import use_case.transaction_history.TransactionHistoryDataAccessInterface;
import use_case.load_categories.LoadCategoriesDataAccessInterface;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;

/** Adapter sharing the same financial store as budgets and rewards. */
public class FileTransactionDataAccessObject implements RecordTransactionDataAccessInterface,
        ViewBudgetProgressTransactionDataAccessInterface, TransactionHistoryDataAccessInterface,
        LoadCategoriesDataAccessInterface {
    private final LoginUserDataAccessInterface users;
    private final FileBudgetDataAccessObject store;

    public FileTransactionDataAccessObject(LoginUserDataAccessInterface users,
            FileBudgetDataAccessObject store) {
        this.users = users;
        this.store = store;
    }

    @Override public String getCurrentUsername() { return users.getCurrentUsername(); }
    @Override public void save(String userId, Transaction transaction) throws IOException {
        store.recordTransaction(userId, transaction);
    }
    @Override public List<Transaction> getTransactions(String userId) {
        try {
            return store.getTransactions(userId);
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Could not read saved transactions.", exception);
        }
    }

    @Override public List<String> getCategoryNames(String userId) {
        List<String> names = new ArrayList<>();
        for (BudgetCategory category : store.getCategories(userId)) {
            names.add(category.getName());
        }
        return names;
    }
}
