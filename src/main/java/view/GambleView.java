package view;

import entity.GambleGame;
import entity.GambleOutcome;
import interface_adapter.gamble.GambleController;
import interface_adapter.gamble.GambleState;
import interface_adapter.gamble.GambleViewModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.function.BiConsumer;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import use_case.gamble.GambleOutputData;
import view.settings.ThemeManager;

/** Displays the gamble screen and handles its user interactions. */
public final class GambleView extends JPanel {
  private final GambleViewModel model;
  private final GambleImageLoader images;
  private final BiConsumer<Component, JOptionPane> exitDialog;
  private final JLabel coins = new JLabel("Reward coins: not loaded");
  private final JComboBox<GambleGame> game = new JComboBox<>(GambleGame.values());
  private final JTextField stake = new JTextField("1", 4);
  private final JComboBox<String> coinGuess = new JComboBox<>(new String[] {"Head", "Tail"});
  private final JComboBox<String> dieOne = dieFaces();
  private final JComboBox<String> dieTwoFirst = dieFaces();
  private final JComboBox<String> dieTwoSecond = dieFaces();
  private final JComboBox<String> exactRank = choices(GambleOutcome.RANKS);
  private final JComboBox<String> exactSuit = choices(GambleOutcome.SUITS);
  private final JComboBox<String> rank = choices(GambleOutcome.RANKS);
  private final JComboBox<String> suit = choices(GambleOutcome.SUITS);
  private final CardLayout guessLayout = new CardLayout();
  private final JPanel guesses = new JPanel(guessLayout);
  private final JLabel image = new JLabel("Result image appears here", SwingConstants.CENTER);
  private final JTextArea message = new JTextArea(5, 52);
  private final JButton play = new JButton("Play");
  private final JButton ruleset = new JButton("Ruleset");
  private final JButton back = new JButton("Back");
  private GambleController controller;
  private Runnable backAction;
  private Runnable rulesAction;
  private boolean working;
  private GambleOutputData displayedResult;
  private SwingWorker<Icon, Void> imageWorker;
  private int imageVersion;
  private Integer entryCoins;
  private Integer latestCoins;

  public GambleView(GambleViewModel model) {
    this(model, GambleImages::load);
  }

  public GambleView(GambleViewModel model, GambleImageLoader images) {
    this(model, images, GambleView::showExitDialog);
  }

  GambleView(
      GambleViewModel model,
      GambleImageLoader images,
      BiConsumer<Component, JOptionPane> exitDialog) {
    this.model = model;
    this.images = images;
    this.exitDialog = exitDialog;
    setLayout(new BorderLayout(12, 12));
    setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
    JPanel header = new JPanel(new GridLayout(0, 1, 0, 6));
    header.add(new JLabel("Gamble with Coins", SwingConstants.CENTER));
    coins.setHorizontalAlignment(SwingConstants.CENTER);
    header.add(coins);
    add(header, BorderLayout.NORTH);

    game.setRenderer(
        new DefaultListCellRenderer() {
          @Override
          public Component getListCellRendererComponent(
              JList<?> list, Object value, int index, boolean selected, boolean focused) {
            super.getListCellRendererComponent(list, value, index, selected, focused);
            if (value instanceof GambleGame) {
              setText(gameName((GambleGame) value));
            }
            return this;
          }
        });
    game.getAccessibleContext().setAccessibleName("Game");
    stake.getAccessibleContext().setAccessibleName("Bet in coins");
    JPanel controls = new JPanel();
    controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
    controls.add(row("Game", game, new JLabel("Bet (1-7 coins)"), stake));
    guesses.add(row("Guess", coinGuess), GambleGame.COIN_FLIP.name());
    guesses.add(row("Guess", dieOne), GambleGame.DICE_ONE_FACE.name());
    guesses.add(
        row("First face", dieTwoFirst, new JLabel("Second face"), dieTwoSecond),
        GambleGame.DICE_TWO_FACES.name());
    guesses.add(
        row("Rank", exactRank, new JLabel("Suit"), exactSuit), GambleGame.CARD_EXACT.name());
    guesses.add(row("Rank", rank), GambleGame.CARD_RANK.name());
    guesses.add(row("Suit", suit), GambleGame.CARD_SUIT.name());
    coinGuess.getAccessibleContext().setAccessibleName("Coin guess");
    dieOne.getAccessibleContext().setAccessibleName("Die face");
    dieTwoFirst.getAccessibleContext().setAccessibleName("First die face");
    dieTwoSecond.getAccessibleContext().setAccessibleName("Second die face");
    exactRank.getAccessibleContext().setAccessibleName("Exact card rank");
    exactSuit.getAccessibleContext().setAccessibleName("Exact card suit");
    rank.getAccessibleContext().setAccessibleName("Card rank");
    suit.getAccessibleContext().setAccessibleName("Card suit");
    controls.add(guesses);

    JPanel center = new JPanel(new BorderLayout(8, 8));
    center.add(controls, BorderLayout.NORTH);
    image.setPreferredSize(new Dimension(230, 230));
    image.getAccessibleContext().setAccessibleName("Last round image");
    center.add(image, BorderLayout.CENTER);
    message.setEditable(false);
    message.setLineWrap(true);
    message.setWrapStyleWord(true);
    message.setFont(UIManager.getFont("Label.font"));
    message.getAccessibleContext().setAccessibleName("Round result");
    center.add(new JScrollPane(message), BorderLayout.SOUTH);
    add(center, BorderLayout.CENTER);
    JPanel buttons = new JPanel();
    buttons.add(play);
    buttons.add(ruleset);
    buttons.add(back);
    add(buttons, BorderLayout.SOUTH);
    game.addActionListener(event -> guessLayout.show(guesses, selectedGame().name()));
    play.addActionListener(event -> playRound());
    ruleset.addActionListener(
        event -> {
          if (!working && rulesAction != null) {
            rulesAction.run();
          }
        });
    back.addActionListener(event -> requestBack());
    model.addListener(this::stateChanged);
    resetForm();
    stateChanged();
    updateButtons();
    setPreferredSize(new Dimension(700, 590));

    KeyShortcuts.bindEnter(this, play);
    KeyShortcuts.bindEscape(this, back);
  }

  public void setController(GambleController controller) {
    this.controller = controller;
    updateButtons();
  }

  public void setBackAction(Runnable action) {
    backAction = action;
    updateButtons();
  }

  public void setRulesAction(Runnable action) {
    rulesAction = action;
    updateButtons();
  }

  /** Clears the completed gambling result and restores the initial form when idle. */
  public void resetForm() {
    if (working) {
      return;
    }
    // AppBuilder calls this only on entry from the main menu, not on return from Ruleset.
    entryCoins = null;
    latestCoins = null;
    game.setSelectedItem(GambleGame.COIN_FLIP);
    stake.setText("1");
    for (JComboBox<?> choice : guessControls()) {
      choice.setSelectedIndex(0);
    }
  }

  private void requestBack() {
    if (working || backAction == null) {
      return;
    }
    if (latestCoins != null && latestCoins == 0) {
      backAction.run();
      return;
    }
    long net = entryCoins == null || latestCoins == null ? 0 : (long) latestCoins - entryCoins;
    String change =
        net == 0
            ? "earned no coins"
            : (net > 0 ? "earned " : "lost ")
                + Math.abs(net)
                + (Math.abs(net) == 1 ? " coin" : " coins");
    String balances =
        "Coins: "
            + (entryCoins == null ? "not loaded" : entryCoins)
            + " -> "
            + (latestCoins == null ? "not loaded" : latestCoins);
    JOptionPane confirmation =
        new JOptionPane(
            balances + "\nYou " + change + ". Are you sure you're going back?",
            JOptionPane.QUESTION_MESSAGE,
            JOptionPane.DEFAULT_OPTION,
            null,
            new String[] {"Stay Here", "Go Back"},
            "Stay Here");
    exitDialog.accept(this, confirmation);
    // Closing the dialog (including Escape) has the same effect as Stay Here.
    if ("Go Back".equals(confirmation.getValue())) {
      backAction.run();
    }
  }

  private static void showExitDialog(Component parent, JOptionPane confirmation) {
    JDialog dialog = confirmation.createDialog(parent, "Gamble with Coins");
    try {
      dialog.setVisible(true);
    } finally {
      dialog.dispose();
    }
  }

  private void playRound() {
    if (working || controller == null) {
      return;
    }
    final GambleGame selected = selectedGame();
    final String bet = stake.getText();
    final int first;
    final int second;
    switch (selected) {
      case COIN_FLIP:
        first = coinGuess.getSelectedIndex();
        second = -1;
        break;
      case DICE_ONE_FACE:
        first = dieOne.getSelectedIndex();
        second = -1;
        break;
      case DICE_TWO_FACES:
        first = dieTwoFirst.getSelectedIndex();
        second = dieTwoSecond.getSelectedIndex();
        break;
      case CARD_EXACT:
        first = exactSuit.getSelectedIndex() * 13 + exactRank.getSelectedIndex();
        second = -1;
        break;
      case CARD_RANK:
        first = rank.getSelectedIndex();
        second = -1;
        break;
      case CARD_SUIT:
        first = suit.getSelectedIndex();
        second = -1;
        break;
      default:
        throw new IllegalStateException("Unknown game.");
    }
    working = true;
    updateButtons();
    ThemeManager.setMessageColor(message, "TextArea.foreground");
    message.setText(selected.isCardGame() ? "Drawing a card..." : "Playing...");
    new SwingWorker<Void, Void>() {
      @Override
      protected Void doInBackground() {
        controller.execute(selected, bet, first, second);
        return null;
      }

      @Override
      protected void done() {
        try {
          get();
        } catch (InterruptedException exception) {
          Thread.currentThread().interrupt();
        } catch (ExecutionException | CancellationException exception) {
          model.setState(
              new GambleState(
                  null,
                  "Could not display the round. Reopen this screen to refresh your balance.",
                  true,
                  null));
        } finally {
          working = false;
          updateButtons();
        }
      }
    }.execute();
  }

  private void updateButtons() {
    play.setEnabled(!working && controller != null);
    ruleset.setEnabled(!working && rulesAction != null);
    back.setEnabled(!working && backAction != null);
    game.setEnabled(!working);
    stake.setEnabled(!working);
    for (JComboBox<?> choice : guessControls()) {
      choice.setEnabled(!working);
    }
  }

  private void stateChanged() {
    GambleState state = model.getState();
    // A failed round may publish no balance; keep the last confirmed balance in that case.
    if (state.getCoins() != null) {
      if (entryCoins == null) {
        entryCoins =
            state.getResult() == null
                ? state.getCoins()
                : state.getCoins() - state.getResult().getNet();
      }
      latestCoins = state.getCoins();
    }
    coins.setText(
        state.getCoins() == null
            ? "Reward coins: not loaded"
            : "Reward coins: " + state.getCoins());
    message.setText(state.getMessage());
    message.setCaretPosition(0);
    String color =
        state.isError()
            ? "App.error"
            : state.getResult() == null
                ? "TextArea.foreground"
                : state.getResult().getNet() > 0 ? "App.success" : "App.error";
    ThemeManager.setMessageColor(message, color);
    if (displayedResult != state.getResult()) {
      displayedResult = state.getResult();
      showImage(displayedResult);
    }
  }

  private void showImage(GambleOutputData result) {
    final int version = ++imageVersion;
    if (imageWorker != null) {
      imageWorker.cancel(true);
    }
    image.setIcon(null);
    image.setText(result == null ? "Result image appears here" : "Loading image...");
    image
        .getAccessibleContext()
        .setAccessibleDescription(result == null ? "" : result.getOutcomeLabel());
    if (result == null) {
      return;
    }
    imageWorker =
        new SwingWorker<Icon, Void>() {
          @Override
          protected Icon doInBackground() throws Exception {
            return images.load(result);
          }

          @Override
          protected void done() {
            if (version != imageVersion) {
              return;
            }
            try {
              Icon icon = get();
              image.setIcon(icon);
              image.setText(icon == null ? "Image unavailable" : "");
            } catch (InterruptedException exception) {
              Thread.currentThread().interrupt();
              image.setText("Image unavailable");
            } catch (ExecutionException | CancellationException exception) {
              image.setText("Image unavailable");
            }
          }
        };
    imageWorker.execute();
  }

  private GambleGame selectedGame() {
    return (GambleGame) game.getSelectedItem();
  }

  private JComboBox<?>[] guessControls() {
    return new JComboBox<?>[] {
      coinGuess, dieOne, dieTwoFirst, dieTwoSecond, exactRank, exactSuit, rank, suit
    };
  }

  private static JComboBox<String> dieFaces() {
    return new JComboBox<>(new String[] {"1", "2", "3", "4", "5", "6"});
  }

  private static JComboBox<String> choices(List<String> values) {
    return new JComboBox<>(values.toArray(new String[0]));
  }

  private static JPanel row(String label, Component... fields) {
    JPanel panel = new JPanel();
    panel.add(new JLabel(label));
    for (Component field : fields) {
      panel.add(field);
    }
    return panel;
  }

  private static String gameName(GambleGame game) {
    switch (game) {
      case COIN_FLIP:
        return "Coin flip";
      case DICE_ONE_FACE:
        return "Dice: one face";
      case DICE_TWO_FACES:
        return "Dice: two faces";
      case CARD_EXACT:
        return "Cards: exact card";
      case CARD_RANK:
        return "Cards: rank";
      case CARD_SUIT:
        return "Cards: suit";
      default:
        throw new IllegalArgumentException("Unknown game.");
    }
  }
}
