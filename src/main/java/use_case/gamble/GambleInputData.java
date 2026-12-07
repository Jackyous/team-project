package use_case.gamble;

import entity.GambleGame;

/** Carries the input values for gamble. */
public final class GambleInputData {
  private final GambleGame game;
  private final String stake;
  private final int firstGuess;
  private final int secondGuess;

  /** Creates a gamble input data value from the supplied fields. */
  public GambleInputData(GambleGame game, String stake, int firstGuess, int secondGuess) {
    this.game = game;
    this.stake = stake;
    this.firstGuess = firstGuess;
    this.secondGuess = secondGuess;
  }

  public GambleGame getGame() {
    return game;
  }

  public String getStake() {
    return stake;
  }

  public int getFirstGuess() {
    return firstGuess;
  }

  public int getSecondGuess() {
    return secondGuess;
  }
}
