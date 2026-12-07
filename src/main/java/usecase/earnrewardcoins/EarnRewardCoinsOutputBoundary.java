package usecase.earnrewardcoins;

/** Defines how earn reward coins results are delivered to the presentation layer. */
public interface EarnRewardCoinsOutputBoundary {
  void prepareSuccessView(EarnRewardCoinsOutputData outputData);

  void prepareFailView(String errorMessage);
}
