package interfaceadapter.earnrewardcoins;

import usecase.earnrewardcoins.EarnRewardCoinsInputBoundary;
import usecase.earnrewardcoins.EarnRewardCoinsInputData;
import usecase.earnrewardcoins.EarnRewardCoinsStatusInputBoundary;

/** Converts view requests into earn reward coins use-case calls. */
public class EarnRewardCoinsController {
  private final EarnRewardCoinsInputBoundary interactor;
  private final EarnRewardCoinsStatusInputBoundary statusInteractor;

  public EarnRewardCoinsController(
      EarnRewardCoinsInputBoundary interactor,
      EarnRewardCoinsStatusInputBoundary statusInteractor) {
    this.interactor = interactor;
    this.statusInteractor = statusInteractor;
  }

  public void execute(String userId) {
    interactor.execute(new EarnRewardCoinsInputData(userId));
  }

  public void loadStatus(String userId) {
    statusInteractor.execute(userId);
  }
}
