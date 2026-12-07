package use_case.gamble;

import entity.GambleGame;
import entity.GambleResult;

/** Carries the results of gamble. */
public final class GambleOutputData {
  private final GambleGame game;
  private final int outcomeIndex;
  private final String outcomeLabel;
  private final String imageUrl;
  private final int stake;
  private final int payout;
  private final int penalty;
  private final int coins;
  private final int net;
  private final boolean joker;

  /** Creates a gamble output data value from the supplied fields. */
  public GambleOutputData(GambleResult result, String imageUrl) {
    game = result.getBet().getGame();
    outcomeIndex = result.getOutcome().getIndex();
    outcomeLabel = result.getOutcome().getLabel();
    this.imageUrl = imageUrl;
    stake = result.getBet().getStake();
    payout = result.getPayout();
    penalty = result.getPenalty();
    coins = result.getAfter();
    net = result.getAfter() - result.getBefore();
    joker = result.getOutcome().isJoker();
  }

  public GambleGame getGame() {
    return game;
  }

  public int getOutcomeIndex() {
    return outcomeIndex;
  }

  public String getOutcomeLabel() {
    return outcomeLabel;
  }

  public String getImageUrl() {
    return imageUrl;
  }

  public int getStake() {
    return stake;
  }

  public int getPayout() {
    return payout;
  }

  public int getPenalty() {
    return penalty;
  }

  public int getCoins() {
    return coins;
  }

  public int getNet() {
    return net;
  }

  public boolean isJoker() {
    return joker;
  }
}
