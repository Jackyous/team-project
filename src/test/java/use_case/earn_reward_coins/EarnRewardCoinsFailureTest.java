package use_case.earn_reward_coins;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Complements the existing DAO-backed tests with commit-boundary failures. */
class EarnRewardCoinsFailureTest {
  private final Clock clock = Clock.fixed(Instant.parse("2026-11-17T00:30:00Z"), ZoneOffset.UTC);
  private final Store store = new Store();
  private final Result result = new Result();

  @Test
  void failedSaveReportsFailureWithoutPresentingCoins() {
    store.failure = new UncheckedIOException(new IOException("disk unavailable"));
    execute();
    assertEquals(1, store.claimCalls);
    assertEquals(0, result.successes);
    assertEquals(1, result.failures);
    assertTrue(result.error.contains("save"));
  }

  @Test
  void duplicateDetectedDuringCommitIsNotPresentedAsSuccess() {
    // An earlier eligibility read can succeed before another request claims.
    store.failure = new IllegalStateException("already claimed");
    execute();
    assertEquals(1, store.claimCalls);
    assertEquals(0, result.successes);
    assertEquals(1, result.failures);
    assertTrue(result.error.contains("already claimed"));
  }

  @ParameterizedTest
  @ValueSource(ints = {0, -1})
  void nonPositiveRewardConfigurationIsRejected(int amount) {
    assertThrows(
        IllegalArgumentException.class,
        () -> new EarnRewardCoinsInteractor(store, result, amount, clock));
    assertEquals(0, store.claimCalls);
  }

  @ParameterizedTest
  @ValueSource(strings = {"0", "-1"})
  void invalidBudgetFromStorageNeverReachesClaim(String amount) {
    store.budget = new BigDecimal(amount);
    execute();
    assertEquals(0, store.claimCalls);
    assertEquals(0, result.successes);
    assertEquals(1, result.failures);
  }

  @Test
  void successReportsBalanceReturnedByStorageAndConfiguredReward() {
    execute();
    assertEquals(1, store.claimCalls);
    assertEquals(7, store.awarded);
    assertEquals(LocalDate.of(2026, 11, 15), store.date);
    assertEquals(1, result.successes);
    assertEquals(0, result.failures);
    assertEquals(7, result.output.getCoinsEarned());
    assertEquals(42, result.output.getNewBalance());
  }

  private void execute() {
    new EarnRewardCoinsInteractor(store, result, 7, clock)
        .execute(new EarnRewardCoinsInputData("alice"));
  }

  private static class Result implements EarnRewardCoinsOutputBoundary {
    int successes;
    int failures;
    String error;
    EarnRewardCoinsOutputData output;

    @Override
    public void prepareSuccessView(EarnRewardCoinsOutputData data) {
      successes++;
      output = data;
    }

    @Override
    public void prepareFailView(String message) {
      failures++;
      error = message;
    }
  }

  private static class Store implements EarnRewardCoinsDataAccessInterface {
    RuntimeException failure;
    BigDecimal budget = new BigDecimal("20");
    int claimCalls;
    int awarded;
    LocalDate date;

    @Override
    public ZoneId getUserTimeZone(String user) {
      return ZoneId.of("America/Toronto");
    }

    @Override
    public Optional<BigDecimal> getBudget(String user, LocalDate date) {
      return Optional.of(budget);
    }

    @Override
    public BigDecimal getTotalSpending(String user, LocalDate date) {
      return BigDecimal.ZERO;
    }

    @Override
    public boolean hasClaimedReward(String user, LocalDate date) {
      return false;
    }

    @Override
    public int getCoinBalance(String user) {
      return 35;
    }

    @Override
    public int claimReward(String user, LocalDate day, int coins) {
      assertEquals("alice", user);
      claimCalls++;
      date = day;
      awarded = coins;
      if (failure != null) {
        throw failure;
      }
      return 42;
    }
  }
}
