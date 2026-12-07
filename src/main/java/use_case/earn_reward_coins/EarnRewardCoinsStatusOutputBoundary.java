package use_case.earn_reward_coins;

/** Defines how earn reward coins status results are delivered to the presentation layer. */
public interface EarnRewardCoinsStatusOutputBoundary {
  void presentStatus(int balance, boolean eligible, boolean alreadyClaimed, String message);
}
