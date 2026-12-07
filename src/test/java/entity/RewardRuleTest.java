package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RewardRuleTest {
  @Test
  void requiresPositiveReward() {
    assertThrows(IllegalArgumentException.class, () -> new RewardRule(0));
    assertThrows(IllegalArgumentException.class, () -> new RewardRule(-1));
    assertEquals(7, new RewardRule(7).getCoinsAwarded());
  }

  @ParameterizedTest
  @CsvSource({
    "100,0,true",
    "100,99.99,true",
    "100,100.00,true",
    "100,100.01,false",
    "0,0,false",
    "-1,0,false",
    "100,-0.01,false"
  })
  void rewardEligibilityUsesInclusiveBudgetBoundary(
      String budget, String spending, boolean eligible) {
    assertEquals(
        eligible, new RewardRule(7).isEligible(new BigDecimal(budget), new BigDecimal(spending)));
  }

  @Test
  void missingBudgetOrSpendingIsNotEligible() {
    RewardRule rule = new RewardRule(7);
    assertFalse(rule.isEligible(null, BigDecimal.ZERO));
    assertFalse(rule.isEligible(BigDecimal.TEN, null));
  }
}
