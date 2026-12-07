package use_case.frisbee_game;

/** Defines the operations available to request frisbee game. */
public interface FrisbeeGameInputBoundary {

  void start(String username, double petX, double petY, double frisbeeX, double frisbeeY);

  void moveFrisbee(double x, double y);

  void update(double elapsedSeconds);

  void pause();

  void resume();

  void exit();
}
