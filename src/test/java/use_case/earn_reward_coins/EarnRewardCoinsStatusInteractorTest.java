package use_case.earn_reward_coins;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Status is a read-only operation; opening the screen never awards coins. */
class EarnRewardCoinsStatusInteractorTest {
  private final Clock clock = Clock.fixed(Instant.parse("2026-11-17T00:30:00Z"), ZoneOffset.UTC);
  private final Store store = new Store();
  private final Result result = new Result();

  @ParameterizedTest
  @CsvSource({
    "20,0,true",
    "20,19.99,true",
    "20,20,true",
    "20,20.01,false",
    "0,0,false",
    "-1,0,false"
  })
  void eligibilityIncludesEqualBudgetAndZeroSpending(
      String budget, String spent, boolean eligible) {
    store.budget = new BigDecimal(budget);
    store.spending = new BigDecimal(spent);
    execute();
    assertEquals(eligible, result.eligible);
    assertFalse(result.claimed);
    assertEquals(35, result.balance);
    assertEquals(1, result.calls);
    assertNotNull(result.message);
    assertFalse(result.message.isBlank());
    assertEquals(0, store.claimCalls);
  }

  @Test
  void missingBudgetIsIneligibleEvenWithNoExpenses() {
    store.budget = null;
    execute();
    assertFalse(result.eligible);
    assertFalse(result.claimed);
    assertEquals(35, result.balance);
    assertEquals(0, store.claimCalls);
  }

  @Test
  void alreadyClaimedIsIneligibleWithoutChangingBalance() {
    store.claimed = true;
    execute();
    assertFalse(result.eligible);
    assertTrue(result.claimed);
    assertEquals(35, result.balance);
    assertEquals(0, store.claimCalls);
  }

  @Test
  void usesUsersYesterdayAtUtcMidnightBoundary() {
    execute();
    assertEquals(3, store.dates.size());
    assertTrue(store.dates.stream().allMatch(LocalDate.of(2026, 11, 15)::equals));
    assertEquals(0, store.claimCalls);
  }

  @Test
  void reopeningReplacesPreviouslyEligibleStatus() {
    execute();
    assertTrue(result.eligible);
    store.claimed = true;
    store.balance = 45;
    execute();
    assertFalse(result.eligible);
    assertTrue(result.claimed);
    assertEquals(45, result.balance);
    assertEquals(2, result.calls);
    assertEquals(0, store.claimCalls);
  }

  private void execute() {
    new EarnRewardCoinsStatusInteractor(store, result, clock).execute("alice");
  }

  private static class Result implements EarnRewardCoinsStatusOutputBoundary {
    int balance;
    int calls;
    boolean eligible;
    boolean claimed;
    String message;

    @Override
    public void presentStatus(int coins, boolean canClaim, boolean alreadyClaimed, String text) {
      calls++;
      balance = coins;
      eligible = canClaim;
      claimed = alreadyClaimed;
      message = text;
    }
  }

  private static class Store implements EarnRewardCoinsDataAccessInterface {
    BigDecimal budget = new BigDecimal("20");
    BigDecimal spending = BigDecimal.ZERO;
    int balance = 35;
    int claimCalls;
    boolean claimed;
    final List<LocalDate> dates = new ArrayList<>();

    private void check(String user) {
      assertEquals("alice", user);
    }

    @Override
    public ZoneId getUserTimeZone(String user) {
      check(user);
      return ZoneId.of("America/Toronto");
    }

    @Override
    public Optional<BigDecimal> getBudget(String user, LocalDate date) {
      check(user);
      dates.add(date);
      return Optional.ofNullable(budget);
    }

    @Override
    public BigDecimal getTotalSpending(String user, LocalDate date) {
      check(user);
      dates.add(date);
      return spending;
    }

    @Override
    public boolean hasClaimedReward(String user, LocalDate date) {
      check(user);
      dates.add(date);
      return claimed;
    }

    @Override
    public int getCoinBalance(String user) {
      check(user);
      return balance;
    }

    @Override
    public int claimReward(String user, LocalDate date, int coins) {
      claimCalls++;
      fail("Loading status must not claim a reward");
      return balance;
    }
  }
}
