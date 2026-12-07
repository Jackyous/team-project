package view;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static view.SwingTestComponents.button;
import static view.SwingTestComponents.find;

import entity.GambleBet;
import entity.GambleGame;
import entity.GambleOutcome;
import interface_adapter.gamble.GamblePresenter;
import interface_adapter.gamble.GambleState;
import interface_adapter.gamble.GambleViewModel;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import use_case.gamble.GambleOutputData;

class GambleExitConfirmationTest {
  @ParameterizedTest
  @CsvSource({
    "1, You earned 1 coin. Are you sure you're going back?",
    "5, You earned 5 coins. Are you sure you're going back?",
    "-1, You lost 1 coin. Are you sure you're going back?",
    "-5, You lost 5 coins. Are you sure you're going back?",
    "0, You earned no coins. Are you sure you're going back?"
  })
  void comparesWithEntryBalanceAndUsesExactText(int net, String expected) throws Exception {
    SwingUtilities.invokeAndWait(
        () -> {
          Harness h = new Harness(20);
          h.balance(30);
          h.balance(20 + net);
          h.back();
          assertEquals("Coins: 20 -> " + (20 + net) + "\n" + expected, h.dialog.get().getMessage());
          assertArrayEquals(new String[] {"Stay Here", "Go Back"}, h.dialog.get().getOptions());
          assertEquals("Stay Here", h.dialog.get().getInitialValue());
          assertEquals(0, h.exits.get());
          assertEquals(20 + net, h.model.getState().getCoins());
        });
  }

  @Test
  void neverPlayingStillConfirmsAndGoBackLeavesOnce() throws Exception {
    SwingUtilities.invokeAndWait(
        () -> {
          Harness h = new Harness(20);
          h.choice = "Go Back";
          h.back();
          assertEquals(
              "Coins: 20 -> 20\nYou earned no coins. Are you sure you're going back?",
              h.dialog.get().getMessage());
          assertEquals(1, h.exits.get());
          assertEquals(20, h.model.getState().getCoins());
        });
  }

  @Test
  void stayingOrClosingKeepsEntryBalanceAndFormAndUsesLatestBalanceNextTime() throws Exception {
    SwingUtilities.invokeAndWait(
        () -> {
          Harness h = new Harness(20);
          h.balance(25);
          JTextField stake = find(h.view, JTextField.class);
          stake.setText("7");
          GambleState before = h.model.getState();
          for (Object dismiss :
              new Object[] {
                "Stay Here", null, JOptionPane.UNINITIALIZED_VALUE, JOptionPane.CLOSED_OPTION
              }) {
            h.choice = dismiss;
            h.back();
            assertEquals(
                "Coins: 20 -> 25\nYou earned 5 coins. Are you sure you're going back?",
                h.dialog.get().getMessage());
            assertSame(before, h.model.getState());
            assertEquals("7", stake.getText());
            assertEquals(0, h.exits.get());
          }
          h.balance(19);
          h.choice = "Go Back";
          h.back();
          assertEquals(
              "Coins: 20 -> 19\nYou lost 1 coin. Are you sure you're going back?",
              h.dialog.get().getMessage());
          assertEquals(1, h.exits.get());
        });
  }

  @Test
  void rulesetBackDoesNotConfirmOrRestartComparison() throws Exception {
    SwingUtilities.invokeAndWait(
        () -> {
          Harness h = new Harness(20);
          AtomicInteger visits = new AtomicInteger();
          AtomicInteger returns = new AtomicInteger();
          final GambleRulesetView rules = new GambleRulesetView(returns::incrementAndGet);
          h.view.setRulesAction(visits::incrementAndGet);
          h.balance(27);
          button(h.view, "Ruleset").doClick();
          button(rules, "Back").doClick();
          assertEquals(1, visits.get());
          assertEquals(1, returns.get());
          assertNull(h.dialog.get());
          h.balance(23);
          h.back();
          assertEquals(
              "Coins: 20 -> 23\nYou earned 3 coins. Are you sure you're going back?",
              h.dialog.get().getMessage());
        });
  }

  @Test
  void reenteringOrChangingAccountStartsNewComparison() throws Exception {
    SwingUtilities.invokeAndWait(
        () -> {
          Harness h = new Harness(20);
          h.balance(25);
          h.choice = "Go Back";
          h.back();
          h.view.resetForm();
          h.presenter.prepareBalanceView(25);
          h.choice = "Stay Here";
          h.back();
          assertEquals(
              "Coins: 25 -> 25\nYou earned no coins. Are you sure you're going back?",
              h.dialog.get().getMessage());
          h.view.resetForm();
          h.presenter.prepareBalanceView(100);
          h.balance(99);
          h.back();
          assertEquals(
              "Coins: 100 -> 99\nYou lost 1 coin. Are you sure you're going back?",
              h.dialog.get().getMessage());
        });
  }

  @Test
  void failedRoundDoesNotErasePreviousGainsOrLosses() throws Exception {
    SwingUtilities.invokeAndWait(
        () -> {
          Harness h = new Harness(20);
          for (int current : new int[] {21, 19}) {
            h.balance(current);
            h.presenter.prepareFailView(
                "Could not complete the round. Your coins were not changed.", null);
            h.back();
            assertEquals(
                "Coins: 20 -> "
                    + current
                    + "\n"
                    + (current > 20
                        ? "You earned 1 coin. Are you sure you're going back?"
                        : "You lost 1 coin. Are you sure you're going back?"),
                h.dialog.get().getMessage());
          }
        });
  }

  @Test
  void initialLoadFailureDoesNotReuseAnotherVisitsBalance() throws Exception {
    SwingUtilities.invokeAndWait(
        () -> {
          Harness h = new Harness(20);
          h.balance(30);
          h.view.resetForm();
          h.presenter.prepareFailView("Please sign in to gamble with coins.", null);
          h.back();
          assertEquals(
              "Coins: not loaded -> not loaded\n"
                  + "You earned no coins. Are you sure you're going back?",
              h.dialog.get().getMessage());
          assertEquals(0, h.exits.get());
        });
  }

  @Test
  void successfulRoundAfterMissingInitialLoadUsesItsPreRoundBalance() throws Exception {
    SwingUtilities.invokeAndWait(
        () -> {
          Harness h = new Harness(20);
          h.view.resetForm();
          h.presenter.prepareSuccessView(
              new GambleOutputData(
                  new GambleBet(GambleGame.COIN_FLIP, 1, 0, -1)
                      .resolve(new GambleOutcome(GambleGame.COIN_FLIP, 0), 10),
                  null));
          h.back();
          assertEquals(
              "Coins: 10 -> 11\nYou earned 1 coin. Are you sure you're going back?",
              h.dialog.get().getMessage());
        });
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 1, 20})
  void currentZeroBalanceSkipsConfirmationWhenBackIsPressed(int initialCoins) throws Exception {
    SwingUtilities.invokeAndWait(
        () -> {
          Harness h = new Harness(initialCoins);
          h.balance(0);
          assertEquals(0, h.exits.get());
          h.back();
          assertNull(h.dialog.get());
          assertEquals(1, h.exits.get());
          assertEquals(0, h.model.getState().getCoins());
        });
  }

  @Test
  void failedAttemptAtZeroStillAllowsImmediateBack() throws Exception {
    SwingUtilities.invokeAndWait(
        () -> {
          Harness h = new Harness(20);
          h.balance(0);
          h.presenter.prepareFailView("Your coins were not changed.", null);
          h.back();
          assertNull(h.dialog.get());
          assertEquals(1, h.exits.get());
        });
  }

  private static final class Harness {
    final GambleViewModel model = new GambleViewModel();
    final GamblePresenter presenter = new GamblePresenter(model);
    final AtomicReference<JOptionPane> dialog = new AtomicReference<>();
    final AtomicInteger exits = new AtomicInteger();
    final GambleView view;
    Object choice = "Stay Here";

    Harness(int initialCoins) {
      view =
          new GambleView(
              model,
              output -> null,
              (parent, pane) -> {
                assertInstanceOf(GambleView.class, parent);
                assertTrue(SwingUtilities.isEventDispatchThread());
                dialog.set(pane);
                pane.setValue(choice);
              });
      view.setBackAction(exits::incrementAndGet);
      presenter.prepareBalanceView(initialCoins);
    }

    void balance(int coins) {
      model.setState(new GambleState(coins, "", false, null));
    }

    void back() {
      button(view, "Back").doClick();
    }
  }
}
