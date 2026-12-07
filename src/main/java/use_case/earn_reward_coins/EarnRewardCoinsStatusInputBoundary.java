package use_case.earn_reward_coins;

/** Defines the operations available to request earn reward coins status. */
public interface EarnRewardCoinsStatusInputBoundary {
  void execute(String userId);
}
