package entity;

import java.math.BigDecimal;

/** Determines reward eligibility from a daily budget and spending. */
public class RewardRule {
  private final int coinsAwarded;

  /** Creates a reward rule with the supplied configuration. */
  public RewardRule(int coinsAwarded) {
    if (coinsAwarded <= 0) {
      throw new IllegalArgumentException("Reward amount must be positive.");
    }
    this.coinsAwarded = coinsAwarded;
  }

  /** Returns whether spending is within a valid daily budget. */
  public boolean isEligible(BigDecimal budget, BigDecimal spending) {
    return budget != null
        && spending != null
        && budget.signum() > 0
        && spending.signum() >= 0
        && spending.compareTo(budget) <= 0;
  }

  public int getCoinsAwarded() {
    return coinsAwarded;
  }
}
