package entity;

/** Validated guesses and whole-coin stake, independent of Swing or the card API. */
public final class GambleBet {
  private final GambleGame game;
  private final int stake;
  private final int firstGuess;
  private final int secondGuess;

  /** Creates a gamble bet with the supplied configuration. */
  public GambleBet(GambleGame game, int stake, int firstGuess, int secondGuess) {
    if (game == null) {
      throw new IllegalArgumentException("Please select a game.");
    }
    if (stake < 1 || stake > 7) {
      throw new IllegalArgumentException("Bet must be a whole number from 1 to 7 coins.");
    }
    int choices = game.getOutcomeCount();
    if (game == GambleGame.CARD_EXACT) {
      choices = 52;
    }
    if (game == GambleGame.CARD_RANK) {
      choices = 13;
    }
    if (game == GambleGame.CARD_SUIT) {
      choices = 4;
    }
    if (firstGuess < 0 || firstGuess >= choices) {
      throw new IllegalArgumentException("Please select a valid guess.");
    }
    if (game == GambleGame.DICE_TWO_FACES) {
      if (secondGuess < 0 || secondGuess >= 6) {
        throw new IllegalArgumentException("Please select a valid second die face.");
      }
    } else if (secondGuess != -1) {
      throw new IllegalArgumentException("This game takes one guess.");
    }
    this.game = game;
    this.stake = stake;
    this.firstGuess = firstGuess;
    this.secondGuess = secondGuess;
  }

  public GambleGame getGame() {
    return game;
  }

  public int getStake() {
    return stake;
  }

  /** Rejects a bet that costs more than the available coin balance. */
  public void validateBalance(int coins) {
    if (coins < stake) {
      throw new IllegalArgumentException("You don't have enough coins for this bet.");
    }
    if ((long) coins - stake + (long) stake * game.getMultiplier() > Integer.MAX_VALUE) {
      throw new IllegalArgumentException("Your coin balance is too high for this bet.");
    }
  }

  /** Resolves the outcome and calculates the balance after this bet. */
  public GambleResult resolve(GambleOutcome outcome, int coins) {
    validateBalance(coins);
    if (outcome == null || outcome.getGame() != game) {
      throw new IllegalArgumentException("Outcome does not match the selected game.");
    }
    int drawn = outcome.getIndex();
    boolean won =
        !outcome.isJoker()
            && (game == GambleGame.CARD_RANK
                ? drawn % 13 == firstGuess
                : game == GambleGame.CARD_SUIT
                    ? drawn / 13 == firstGuess
                    : drawn == firstGuess
                        || (game == GambleGame.DICE_TWO_FACES && drawn == secondGuess));
    int payout = won ? stake * game.getMultiplier() : 0;
    int penalty = outcome.isJoker() ? Math.min(stake, coins - stake) : 0;
    int after = Math.addExact(coins - stake - penalty, payout);
    return new GambleResult(this, outcome, coins, after, payout, penalty);
  }
}
