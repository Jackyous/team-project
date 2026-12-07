package use_case.transaction_history;

public interface TransactionHistoryOutputBoundary {
    void prepareSuccessView(TransactionHistoryOutputData data);
    void prepareFailView(String error);
}
