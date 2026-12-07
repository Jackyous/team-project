package use_case.gamble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import entity.GambleGame;
import entity.GambleOutcome;
import entity.GambleResult;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class GambleInteractorTest {
  private final Store store = new Store();
  private final Presenter presenter = new Presenter();
  private int draws;
  private final GambleOutcomeGateway gateway =
      game -> {
        draws++;
        return new GambleDraw(new GambleOutcome(game, 0), null);
      };
  private final GambleInteractor interactor = new GambleInteractor(store, gateway, presenter);

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {" ", "0", "8", "-1", "1.0", "1e0", "+1", "1 2", "999999999999999999"})
  void invalidStakesNeverDrawOrSave(String stake) {
    interactor.execute(new GambleInputData(GambleGame.COIN_FLIP, stake, 0, -1));
    assertNotNull(presenter.error);
    assertEquals(0, draws);
    assertEquals(0, store.saves);
    assertEquals(20, store.balance);
  }

  @Test
  void insufficientFundsInvalidFacesAndOverflowDoNotDraw() {
    store.balance = 6;
    interactor.execute(new GambleInputData(GambleGame.COIN_FLIP, "7", 0, -1));
    assertNotNull(presenter.error);
    store.balance = 20;
    interactor.execute(new GambleInputData(GambleGame.DICE_TWO_FACES, "1", 0, 6));
    store.balance = Integer.MAX_VALUE;
    interactor.execute(new GambleInputData(GambleGame.COIN_FLIP, "1", 0, -1));
    assertEquals(0, draws);
    assertEquals(0, store.saves);
  }

  @Test
  void duplicateFacesCanWinOrLoseAndSaveOnePayout() {
    interactor.execute(new GambleInputData(GambleGame.DICE_TWO_FACES, "2", 0, 0));
    assertNull(presenter.error);
    assertEquals(24, store.balance);
    assertEquals(6, presenter.output.getPayout());
    interactor.execute(new GambleInputData(GambleGame.DICE_TWO_FACES, "2", 1, 1));
    assertEquals(22, store.balance);
    assertEquals(0, presenter.output.getPayout());
    assertEquals(2, draws);
    assertEquals(2, store.saves);
  }

  @Test
  void missingAccountCannotLoadOrPlay() {
    store.user = null;
    interactor.load();
    assertNull(presenter.coins);
    assertNotNull(presenter.error);
    interactor.execute(new GambleInputData(GambleGame.COIN_FLIP, "1", 0, -1));
    assertEquals(0, draws);
    assertEquals(0, store.saves);
  }

  @Test
  void repeatedValidRoundsSaveTheirWholePayoutWithoutTheDailyLimit() {
    for (int i = 0; i < 100; i++) {
      interactor.execute(new GambleInputData(GambleGame.COIN_FLIP, " 7 ", 0, -1));
    }
    assertEquals(720, store.balance);
    assertEquals(100, draws);
    assertEquals(100, store.saves);
    assertEquals(720, presenter.output.getCoins());
    assertEquals(14, presenter.output.getPayout());
    assertEquals(7, presenter.output.getNet());
  }

  @Test
  void networkAndSaveFailuresDoNotAnnounceTheWinOrChangeCoins() {
    GambleInteractor offline =
        new GambleInteractor(
            store,
            game -> {
              throw new IOException("offline");
            },
            presenter);
    offline.execute(new GambleInputData(GambleGame.CARD_RANK, "7", 0, -1));
    assertEquals(20, store.balance);
    assertEquals(0, store.saves);
    assertNull(presenter.output);
    assertTrue(presenter.error.contains("coins were not changed"));
    store.failSave = true;
    interactor.execute(new GambleInputData(GambleGame.COIN_FLIP, "7", 0, -1));
    assertEquals(20, store.balance);
    assertNull(presenter.output);
  }

  @Test
  void changingAccountsDuringTheDrawCannotCreditEitherAccount() {
    GambleInteractor changed =
        new GambleInteractor(
            store,
            game -> {
              store.user = "bob";
              return new GambleDraw(new GambleOutcome(game, 0), null);
            },
            presenter);
    changed.execute(new GambleInputData(GambleGame.COIN_FLIP, "7", 0, -1));
    assertEquals(0, store.saves);
    assertEquals(20, store.balance);
    assertNull(presenter.coins);
    assertTrue(presenter.error.contains("account changed"));
  }

  @Test
  void loadingBalanceDoesNotDrawOrSave() {
    interactor.load();
    assertEquals(20, presenter.coins);
    assertNull(presenter.error);
    assertNull(presenter.output);
    assertEquals(0, draws);
    assertEquals(0, store.saves);
  }

  @Test
  void nullInputAndBlankAccountCannotDraw() {
    interactor.execute(null);
    assertNotNull(presenter.error);
    assertNull(presenter.output);
    store.user = "  ";
    interactor.load();
    assertNull(presenter.coins);
    assertEquals("Please sign in to gamble with coins.", presenter.error);
    assertEquals(0, draws);
    assertEquals(0, store.saves);
  }

  @Test
  void storageReadFailureDoesNotPublishStaleBalanceOrDraw() {
    GambleCoinDataAccessInterface broken =
        new GambleCoinDataAccessInterface() {
          @Override
          public String getCurrentUsername() {
            return "alice";
          }

          @Override
          public int getCoinBalance(String username) {
            throw new IllegalStateException("Could not read coins");
          }

          @Override
          public void saveRound(String user, GambleResult result) {
            fail("Must not save");
          }
        };
    GambleInteractor failing = new GambleInteractor(broken, gateway, presenter);
    failing.load();
    assertEquals("Could not read coins", presenter.error);
    assertNull(presenter.coins);
    failing.execute(new GambleInputData(GambleGame.COIN_FLIP, "1", 0, -1));
    assertEquals("Could not read coins", presenter.error);
    assertNull(presenter.output);
    assertEquals(0, draws);
  }

  @Test
  void coinConflictAtCommitDoesNotAnnounceTheWin() {
    GambleCoinDataAccessInterface changed =
        new GambleCoinDataAccessInterface() {
          @Override
          public String getCurrentUsername() {
            return "alice";
          }

          @Override
          public int getCoinBalance(String username) {
            return 20;
          }

          @Override
          public void saveRound(String user, GambleResult result) {
            throw new IllegalStateException("Your coin balance changed. Please try again.");
          }
        };
    new GambleInteractor(changed, gateway, presenter)
        .execute(new GambleInputData(GambleGame.COIN_FLIP, "1", 0, -1));
    assertEquals(1, draws);
    assertNull(presenter.output);
    assertNull(presenter.coins);
    assertEquals("Your coin balance changed. Please try again.", presenter.error);
  }

  private static final class Store implements GambleCoinDataAccessInterface {
    String user = "alice";
    int balance = 20;
    int saves;
    boolean failSave;

    @Override
    public String getCurrentUsername() {
      return user;
    }

    @Override
    public int getCoinBalance(String username) {
      return balance;
    }

    @Override
    public void saveRound(String username, GambleResult result) throws IOException {
      if (failSave) {
        throw new IOException("disk unavailable");
      }
      assertEquals(balance, result.getBefore());
      balance = result.getAfter();
      saves++;
    }
  }

  private static final class Presenter implements GambleOutputBoundary {
    Integer coins;
    String error;
    GambleOutputData output;

    @Override
    public void prepareBalanceView(int coins) {
      this.coins = coins;
    }

    @Override
    public void prepareSuccessView(GambleOutputData output) {
      this.output = output;
    }

    @Override
    public void prepareFailView(String message, Integer coins) {
      error = message;
      this.coins = coins;
    }
  }
}
