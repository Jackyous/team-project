package use_case.gamble;

public interface GambleOutputBoundary {
    void prepareBalanceView(int coins);
    void prepareSuccessView(GambleOutputData output);
    void prepareFailView(String message, Integer coins);
}
