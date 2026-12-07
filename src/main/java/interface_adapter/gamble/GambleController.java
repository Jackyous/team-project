package interface_adapter.gamble;

import entity.GambleGame;
import use_case.gamble.GambleInputBoundary;
import use_case.gamble.GambleInputData;

/** Converts view requests into gamble use-case calls. */
public final class GambleController {
  private final GambleInputBoundary interactor;

  public GambleController(GambleInputBoundary interactor) {
    this.interactor = interactor;
  }

  public void load() {
    interactor.load();
  }

  public void execute(GambleGame game, String stake, int firstGuess, int secondGuess) {
    interactor.execute(new GambleInputData(game, stake, firstGuess, secondGuess));
  }
}
