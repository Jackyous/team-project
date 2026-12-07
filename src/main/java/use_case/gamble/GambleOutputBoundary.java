package use_case.gamble;

/** Defines how gamble results are delivered to the presentation layer. */
public interface GambleOutputBoundary {
  void prepareBalanceView(int coins);

  void prepareSuccessView(GambleOutputData output);

  void prepareFailView(String message, Integer coins);
}
