package use_case.earn_reward_coins;

/** Defines the operations available to request earn reward coins. */
public interface EarnRewardCoinsInputBoundary {
  void execute(EarnRewardCoinsInputData inputData);
}
