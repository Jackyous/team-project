package use_case.frisbee_game;

/** Defines how frisbee game results are delivered to the presentation layer. */
public interface FrisbeeGameOutputBoundary {

  void presentGame(FrisbeeGameOutputData outputData);

  void presentReward(String message);
}
