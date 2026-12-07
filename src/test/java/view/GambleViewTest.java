package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static view.SwingTestComponents.button;
import static view.SwingTestComponents.find;

import entity.GambleBet;
import entity.GambleGame;
import entity.GambleOutcome;
import interface_adapter.gamble.GambleController;
import interface_adapter.gamble.GamblePresenter;
import interface_adapter.gamble.GambleState;
import interface_adapter.gamble.GambleViewModel;
import java.awt.Component;
import java.awt.Container;
import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.Icon;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import use_case.gamble.GambleInputBoundary;
import use_case.gamble.GambleInputData;
import use_case.gamble.GambleOutputData;

class GambleViewTest {
  @Test
  void playRunsOffEdtBlocksDuplicateClicksAndImageFailureNeverRedraws() throws Exception {
    CountDownLatch started = new CountDownLatch(1);
    CountDownLatch finish = new CountDownLatch(1);
    CountDownLatch imageAttempted = new CountDownLatch(1);
    AtomicInteger calls = new AtomicInteger();
    AtomicInteger backCalls = new AtomicInteger();
    AtomicInteger rulesCalls = new AtomicInteger();
    AtomicReference<GambleView> viewRef = new AtomicReference<>();
    AtomicReference<GambleViewModel> modelRef = new AtomicReference<>();
    SwingUtilities.invokeAndWait(
        () -> {
          GambleViewModel model = new GambleViewModel();
          modelRef.set(model);
          final GamblePresenter presenter = new GamblePresenter(model, SwingUtilities::invokeLater);
          GambleView view =
              new GambleView(
                  model,
                  output -> {
                    imageAttempted.countDown();
                    throw new IOException("missing image");
                  },
                  (parent, confirmation) -> {
                    assertEquals(
                        "Coins: 10 -> 11\nYou earned 1 coin. Are you sure you're going back?",
                        confirmation.getMessage());
                    confirmation.setValue("Go Back");
                  });
          viewRef.set(view);
          model.setState(new GambleState(10, "", false, null));
          view.setBackAction(backCalls::incrementAndGet);
          view.setRulesAction(rulesCalls::incrementAndGet);
          view.setController(
              new GambleController(
                  new GambleInputBoundary() {
                    @Override
                    public void load() {}

                    @Override
                    public void execute(GambleInputData input) {
                      assertFalse(SwingUtilities.isEventDispatchThread());
                      calls.incrementAndGet();
                      started.countDown();
                      try {
                        assertTrue(finish.await(5, TimeUnit.SECONDS));
                      } catch (InterruptedException e) {
                        throw new AssertionError(e);
                      }
                      presenter.prepareSuccessView(
                          new GambleOutputData(
                              new GambleBet(input.getGame(), 1, 0, -1)
                                  .resolve(new GambleOutcome(input.getGame(), 0), 10),
                              null));
                    }
                  }));
          button(view, "Play").doClick();
          assertFalse(button(view, "Play").isEnabled());
          assertFalse(button(view, "Back").isEnabled());
          assertFalse(button(view, "Ruleset").isEnabled());
          button(view, "Play").doClick();
        });
    assertTrue(started.await(3, TimeUnit.SECONDS));
    assertEquals(1, calls.get());
    finish.countDown();
    assertTrue(imageAttempted.await(3, TimeUnit.SECONDS));
    awaitUi(
        () ->
            button(viewRef.get(), "Play").isEnabled()
                && labelWithText(viewRef.get(), "Image unavailable") != null);
    SwingUtilities.invokeAndWait(
        () -> {
          assertEquals(11, modelRef.get().getState().getCoins());
          assertTrue(modelRef.get().getState().getMessage().contains("Net change: +1"));
          button(viewRef.get(), "Ruleset").doClick();
          button(viewRef.get(), "Back").doClick();
          assertEquals(1, rulesCalls.get());
          assertEquals(1, backCalls.get());
          assertEquals(1, calls.get());
        });
  }

  @Test
  void allModesPassTheCorrectGuessesAndRulesetHasBack() throws Exception {
    AtomicReference<GambleInputData> submitted = new AtomicReference<>();
    AtomicReference<GambleView> viewRef = new AtomicReference<>();
    SwingUtilities.invokeAndWait(
        () -> {
          GambleView view = new GambleView(new GambleViewModel(), output -> null);
          viewRef.set(view);
          view.setController(
              new GambleController(
                  new GambleInputBoundary() {
                    @Override
                    public void load() {}

                    @Override
                    public void execute(GambleInputData input) {
                      submitted.set(input);
                    }
                  }));
        });
    for (GambleGame mode : GambleGame.values()) {
      submitted.set(null);
      SwingUtilities.invokeAndWait(
          () -> {
            JComboBox<?> game = named(viewRef.get(), JComboBox.class, "Game");
            game.setSelectedItem(mode);
            named(viewRef.get(), JTextField.class, "Bet in coins").setText("7");
            if (mode == GambleGame.CARD_EXACT) {
              named(viewRef.get(), JComboBox.class, "Exact card rank").setSelectedIndex(9);
              named(viewRef.get(), JComboBox.class, "Exact card suit").setSelectedIndex(1);
            }
            button(viewRef.get(), "Play").doClick();
          });
      awaitUi(() -> button(viewRef.get(), "Play").isEnabled());
      assertNotNull(submitted.get());
      assertEquals(mode, submitted.get().getGame());
      assertEquals("7", submitted.get().getStake());
      if (mode == GambleGame.DICE_TWO_FACES) {
        assertEquals(0, submitted.get().getFirstGuess());
        assertEquals(0, submitted.get().getSecondGuess());
      }
      if (mode == GambleGame.CARD_EXACT) {
        assertEquals(22, submitted.get().getFirstGuess());
      }
    }
    SwingUtilities.invokeAndWait(
        () -> {
          AtomicInteger calls = new AtomicInteger();
          GambleRulesetView rules = new GambleRulesetView(calls::incrementAndGet);
          String text = find(rules, JTextArea.class).getText();
          assertTrue(text.contains("52 ordinary cards plus 2 jokers"));
          assertTrue(text.contains("negative expected net gain"));
          assertTrue(text.contains("net gain is 14"));
          button(rules, "Back").doClick();
          assertEquals(1, calls.get());
        });
  }

  @Test
  void suppliedCoinAndAllSixDiceImagesLoadFromClasspath() throws Exception {
    for (GambleGame game : new GambleGame[] {GambleGame.COIN_FLIP, GambleGame.DICE_ONE_FACE}) {
      for (int index = 0; index < game.getOutcomeCount(); index++) {
        GambleOutputData output =
            new GambleOutputData(
                new GambleBet(game, 1, index, -1).resolve(new GambleOutcome(game, index), 10),
                null);
        Icon icon = GambleImages.load(output);
        assertTrue(icon.getIconWidth() > 0 && icon.getIconWidth() <= 210);
        assertTrue(icon.getIconHeight() > 0 && icon.getIconHeight() <= 210);
      }
    }
  }

  private static <T extends JComponent> T named(Container parent, Class<T> type, String name) {
    for (Component child : parent.getComponents()) {
      if (type.isInstance(child) && name.equals(child.getAccessibleContext().getAccessibleName())) {
        return type.cast(child);
      }
      if (child instanceof Container) {
        T found = named((Container) child, type, name);
        if (found != null) {
          return found;
        }
      }
    }
    return null;
  }

  private static JLabel labelWithText(Container parent, String text) {
    for (Component child : parent.getComponents()) {
      if (child instanceof JLabel && text.equals(((JLabel) child).getText())) {
        return (JLabel) child;
      }
      if (child instanceof Container) {
        JLabel found = labelWithText((Container) child, text);
        if (found != null) {
          return found;
        }
      }
    }
    return null;
  }

  private static void awaitUi(java.util.function.BooleanSupplier condition) throws Exception {
    for (int i = 0; i < 100; i++) {
      AtomicReference<Boolean> ready = new AtomicReference<>();
      SwingUtilities.invokeAndWait(() -> ready.set(condition.getAsBoolean()));
      if (ready.get()) {
        return;
      }
      Thread.sleep(20);
    }
    fail("Timed out waiting for Swing worker");
  }
}
