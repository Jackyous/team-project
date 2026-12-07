package interface_adapter.frisbee_game;

/** Stores the values displayed by the frisbee game view. */
public class FrisbeeGameState {

  private final double petX;
  private final double petY;
  private final double frisbeeX;
  private final double frisbeeY;
  private final boolean paused;
  private final boolean gameOver;
  private final double survivalSeconds;

  /** Creates a frisbee game state value from the supplied fields. */
  public FrisbeeGameState(
      double petX,
      double petY,
      double frisbeeX,
      double frisbeeY,
      boolean paused,
      boolean gameOver,
      double survivalSeconds) {
    this.petX = petX;
    this.petY = petY;
    this.frisbeeX = frisbeeX;
    this.frisbeeY = frisbeeY;
    this.paused = paused;
    this.gameOver = gameOver;
    this.survivalSeconds = survivalSeconds;
  }

  public double getPetX() {
    return petX;
  }

  public double getPetY() {
    return petY;
  }

  public double getFrisbeeX() {
    return frisbeeX;
  }

  public double getFrisbeeY() {
    return frisbeeY;
  }

  public boolean isPaused() {
    return paused;
  }

  public boolean isGameOver() {
    return gameOver;
  }

  public double getSurvivalSeconds() {
    return this.survivalSeconds;
  }
}
