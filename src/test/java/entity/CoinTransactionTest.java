package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class CoinTransactionTest {
  private final LocalDate date = LocalDate.of(2026, 12, 6);
  private final Instant created = Instant.parse("2026-12-07T00:01:00Z");

  @Test
  void keepsRewardDaySeparateFromClaimTimestamp() {
    CoinTransaction transaction = new CoinTransaction("claim-1", "alice", 7, date, created);
    assertEquals("claim-1", transaction.getTransactionId());
    assertEquals("alice", transaction.getUserId());
    assertEquals(7, transaction.getCoinsEarned());
    assertEquals(date, transaction.getRewardDate());
    assertEquals(created, transaction.getCreatedAt());
  }

  @Test
  void rejectsNonPositiveRewardAndMissingIdentityOrDates() {
    for (int coins : new int[] {0, -1}) {
      assertThrows(
          IllegalArgumentException.class,
          () -> new CoinTransaction("id", "alice", coins, date, created));
    }
    assertThrows(
        NullPointerException.class, () -> new CoinTransaction(null, "alice", 1, date, created));
    assertThrows(
        NullPointerException.class, () -> new CoinTransaction("id", null, 1, date, created));
    assertThrows(
        NullPointerException.class, () -> new CoinTransaction("id", "alice", 1, null, created));
    assertThrows(
        NullPointerException.class, () -> new CoinTransaction("id", "alice", 1, date, null));
  }
}
