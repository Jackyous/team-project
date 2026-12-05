package use_case.frisbee_game;

public interface FrisbeeGameOutputBoundary {

    void presentGame(FrisbeeGameOutputData outputData);

    void presentReward(String message);
}