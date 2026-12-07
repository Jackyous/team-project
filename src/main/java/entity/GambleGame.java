package entity;

/** Multipliers are total payouts, including the stake. */
public enum GambleGame {
  COIN_FLIP(2, 2),
  DICE_ONE_FACE(6, 6),
  DICE_TWO_FACES(3, 6),
  CARD_EXACT(52, 54),
  CARD_RANK(13, 54),
  CARD_SUIT(4, 54);

  private final int multiplier;
  private final int outcomeCount;

  GambleGame(int multiplier, int outcomeCount) {
    this.multiplier = multiplier;
    this.outcomeCount = outcomeCount;
  }

  public int getMultiplier() {
    return multiplier;
  }

  public int getOutcomeCount() {
    return outcomeCount;
  }

  public boolean isCardGame() {
    return outcomeCount == 54;
  }
}
