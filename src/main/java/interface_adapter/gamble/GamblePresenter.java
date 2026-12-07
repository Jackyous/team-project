package interface_adapter.gamble;

import java.util.function.Consumer;
import use_case.gamble.GambleOutputBoundary;
import use_case.gamble.GambleOutputData;

/** Converts gamble results into state for the view. */
public final class GamblePresenter implements GambleOutputBoundary {
  private final GambleViewModel model;
  private final Consumer<Runnable> dispatch;

  public GamblePresenter(GambleViewModel model) {
    this(model, Runnable::run);
  }

  public GamblePresenter(GambleViewModel model, Consumer<Runnable> dispatch) {
    this.model = model;
    this.dispatch = dispatch;
  }

  @Override
  public void prepareBalanceView(int coins) {
    publish(new GambleState(coins, "Choose a game and a guess, then place your bet.", false, null));
  }

  @Override
  public void prepareSuccessView(GambleOutputData output) {
    String verdict =
        output.isJoker() ? "Joker!" : output.getPayout() > 0 ? "You won!" : "No win this round.";
    String message =
        verdict
            + " Result: "
            + output.getOutcomeLabel()
            + "\nBet: "
            + formatCoins(output.getStake())
            + " | Total payout: "
            + formatCoins(output.getPayout());
    if (output.isJoker()) {
      message += "\nExtra joker deduction: " + formatCoins(output.getPenalty());
      if (output.getPenalty() < output.getStake()) {
        message += " (balance stops at zero)";
      }
    }
    message += "\nNet change: " + (output.getNet() > 0 ? "+" : "") + formatCoins(output.getNet());
    publish(new GambleState(output.getCoins(), message, false, output));
  }

  @Override
  public void prepareFailView(String message, Integer coins) {
    publish(new GambleState(coins, message, true, null));
  }

  private static String formatCoins(int amount) {
    return amount + (amount == 1 || amount == -1 ? " coin" : " coins");
  }

  private void publish(GambleState state) {
    dispatch.accept(() -> model.setState(state));
  }
}
