package interface_adapter.transaction_history;

import use_case.transaction_history.TransactionHistoryInputBoundary;

public final class TransactionHistoryController {
    private final TransactionHistoryInputBoundary interactor;

    public TransactionHistoryController(TransactionHistoryInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute() { interactor.execute(); }
}
