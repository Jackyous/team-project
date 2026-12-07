package entity;

import java.util.List;
import java.util.Objects;

/** Coin: 0/1; die: 0..5; cards: suit * 13 + rank, then jokers 52/53. */
public final class GambleOutcome {
  public static final List<String> RANKS =
      List.of("Ace", "2", "3", "4", "5", "6", "7", "8", "9", "10", "Jack", "Queen", "King");
  public static final List<String> SUITS = List.of("Spades", "Hearts", "Diamonds", "Clubs");
  private static final String RANK_CODES = "A234567890JQK";
  private static final String SUIT_CODES = "SHDC";
  private final GambleGame game;
  private final int index;

  /** Creates a gamble outcome with the supplied configuration. */
  public GambleOutcome(GambleGame game, int index) {
    this.game = Objects.requireNonNull(game);
    if (index < 0 || index >= game.getOutcomeCount()) {
      throw new IllegalArgumentException("Invalid game outcome.");
    }
    this.index = index;
  }

  /** Converts a card code into an outcome for the selected card game. */
  public static GambleOutcome fromCardCode(GambleGame game, String code) {
    if (game == null || !game.isCardGame() || code == null || code.length() != 2) {
      throw new IllegalArgumentException("Invalid card response.");
    }
    if (code.equals("X1") || code.equals("X2")) {
      return new GambleOutcome(game, code.equals("X1") ? 52 : 53);
    }
    int rank = RANK_CODES.indexOf(code.charAt(0));
    int suit = SUIT_CODES.indexOf(code.charAt(1));
    if (rank < 0 || suit < 0) {
      throw new IllegalArgumentException("Invalid card response.");
    }
    return new GambleOutcome(game, suit * 13 + rank);
  }

  public GambleGame getGame() {
    return game;
  }

  public int getIndex() {
    return index;
  }

  public boolean isJoker() {
    return game.isCardGame() && index >= 52;
  }

  /** Returns the display label for this outcome. */
  public String getLabel() {
    if (game == GambleGame.COIN_FLIP) {
      return index == 0 ? "Heads" : "Tails";
    }
    if (!game.isCardGame()) {
      return "Die face " + (index + 1);
    }
    if (isJoker()) {
      return "Joker " + (index - 51);
    }
    return RANKS.get(index % 13) + " of " + SUITS.get(index / 13);
  }
}
