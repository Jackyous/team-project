package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CoinWalletTest {
  @Test
  void requiresOwnerAndNonNegativeStartingCoins() {
    assertThrows(NullPointerException.class, () -> new CoinWallet(null, 0));
    assertThrows(IllegalArgumentException.class, () -> new CoinWallet("alice", -1));
  }

  @Test
  void successiveRewardsAccumulateForTheSameOwner() {
    CoinWallet wallet = new CoinWallet("alice", 0);
    wallet.addCoins(3);
    wallet.addCoins(7);
    assertEquals("alice", wallet.getUserId());
    assertEquals(10, wallet.getBalance());
  }

  @ParameterizedTest
  @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
  void invalidRewardDoesNotChangeBalance(int amount) {
    CoinWallet wallet = new CoinWallet("alice", 5);
    assertThrows(IllegalArgumentException.class, () -> wallet.addCoins(amount));
    assertEquals(5, wallet.getBalance());
  }

  @Test
  void overflowDoesNotWrapOrChangeBalance() {
    CoinWallet wallet = new CoinWallet("alice", Integer.MAX_VALUE - 1);
    wallet.addCoins(1);
    assertThrows(ArithmeticException.class, () -> wallet.addCoins(1));
    assertEquals(Integer.MAX_VALUE, wallet.getBalance());
  }
}
