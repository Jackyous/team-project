package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Budget;
import entity.GambleBet;
import entity.GambleGame;
import entity.GambleOutcome;
import entity.GambleResult;
import entity.Transaction;
import entity.Wallet;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GamblePersistenceTest {
  @TempDir Path directory;
  private final LocalDate day = LocalDate.of(2026, 11, 30);

  private Path file() {
    return directory.resolve("budgets.json");
  }

  private FileBudgetDataAccessObject open() {
    return new FileBudgetDataAccessObject(file().toString());
  }

  private InMemoryUserDataAccessObject users(String name) {
    InMemoryUserDataAccessObject users = new InMemoryUserDataAccessObject();
    users.setCurrentUsername(name);
    return users;
  }

  private GambleResult win(int before) {
    return new GambleBet(GambleGame.COIN_FLIP, 7, 0, -1)
        .resolve(new GambleOutcome(GambleGame.COIN_FLIP, 0), before);
  }

  @Test
  void restartAndPetShopShareCoinsWithoutChangingMoneyTransactionsOrRewards() throws Exception {
    FileBudgetDataAccessObject store = open();
    store.saveWallet("alice", new Wallet(new BigDecimal("200")));
    store.saveBudgetEffectiveOn("alice", new Budget(new BigDecimal("50")), day);
    store.recordTransaction(
        "alice", new Transaction(new BigDecimal("12.50"), Transaction.Type.EXPENSE, day, "Lunch"));
    store.claimReward("alice", day, 20);
    store.claimReward("google:bob", day, 9);
    final JSONObject before = new JSONObject(Files.readString(file()));
    FileGambleCoinDataAccessObject adapter =
        new FileGambleCoinDataAccessObject(users("alice"), store);
    adapter.saveRound("alice", win(20));
    assertEquals(27, open().getCoinBalance("alice"));
    assertEquals(9, open().getCoinBalance("google:bob"));
    JSONObject after = new JSONObject(Files.readString(file()));
    before.getJSONObject("alice").remove("coinBalance");
    after.getJSONObject("alice").remove("coinBalance");
    assertTrue(before.similar(after));
    EarnRewardCoinsDataAccessObject shared =
        new EarnRewardCoinsDataAccessObject(
            new FileTransactionDataAccessObject(users("alice"), store), store);
    assertEquals(27, shared.getCoinBalance("alice"));
    assertEquals(24, shared.spendCoins("alice", 3));
    assertEquals(24, adapter.getCoinBalance("alice"));
    assertTrue(store.hasClaimedReward("alice", day));
  }

  @Test
  void jokerFloorPersistsEvenWithoutAnyFinancialSetup() throws Exception {
    FileBudgetDataAccessObject store = open();
    store.claimReward("alice", day, 10);
    GambleResult result =
        new GambleBet(GambleGame.CARD_SUIT, 7, 0, -1)
            .resolve(new GambleOutcome(GambleGame.CARD_SUIT, 53), 10);
    new FileGambleCoinDataAccessObject(users("alice"), store).saveRound("alice", result);
    assertEquals(0, open().getCoinBalance("alice"));
    assertNull(store.getWallet("alice"));
    assertFalse(store.hasBudget("alice"));
    assertTrue(store.getTransactions("alice").isEmpty());
  }

  @Test
  void failedFileReplacementLeavesMemoryAndLastSavedCoinsUntouched() throws Exception {
    FileBudgetDataAccessObject store = open();
    store.claimReward("alice", day, 20);
    Path backup = directory.resolve("backup.json");
    Files.move(file(), backup);
    Files.createDirectory(file());
    Files.writeString(file().resolve("blocker"), "unavailable destination");
    assertThrows(
        IOException.class,
        () ->
            new FileGambleCoinDataAccessObject(users("alice"), store).saveRound("alice", win(20)));
    assertEquals(20, store.getCoinBalance("alice"));
    assertEquals(20, new FileBudgetDataAccessObject(backup.toString()).getCoinBalance("alice"));
  }

  @Test
  void accountSwitchAndChangedBalanceRejectStaleRound() throws Exception {
    FileBudgetDataAccessObject store = open();
    store.claimReward("alice", day, 20);
    InMemoryUserDataAccessObject users = users("alice");
    FileGambleCoinDataAccessObject adapter = new FileGambleCoinDataAccessObject(users, store);
    users.setCurrentUsername("bob");
    assertThrows(IllegalStateException.class, () -> adapter.saveRound("alice", win(20)));
    assertEquals(0, store.getCoinBalance("bob"));
    users.setCurrentUsername("alice");
    store.spendCoins("alice", 1);
    assertThrows(IllegalStateException.class, () -> adapter.saveRound("alice", win(20)));
    assertEquals(19, open().getCoinBalance("alice"));
  }

  @Test
  void twoConcurrentUpdatesCannotSettleTheSameStartingBalanceTwice() throws Exception {
    FileBudgetDataAccessObject store = open();
    store.claimReward("alice", day, 20);
    FileGambleCoinDataAccessObject adapter =
        new FileGambleCoinDataAccessObject(users("alice"), store);
    ExecutorService pool = Executors.newFixedThreadPool(2);
    try {
      Callable<Boolean> play =
          () -> {
            try {
              adapter.saveRound("alice", win(20));
              return true;
            } catch (IllegalStateException stale) {
              return false;
            }
          };
      Future<Boolean> first = pool.submit(play);
      Future<Boolean> second = pool.submit(play);
      assertNotEquals(first.get(), second.get());
      assertEquals(27, open().getCoinBalance("alice"));
    } finally {
      pool.shutdownNow();
    }
  }
}
