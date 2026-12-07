package interface_adapter.frisbee_game;

import use_case.frisbee_game.FrisbeeGameInputBoundary;

public class FrisbeeGameController {

    private final FrisbeeGameInputBoundary interactor;

    public FrisbeeGameController(
            FrisbeeGameInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void start(String username, double petX, double petY,
                      double frisbeeX, double frisbeeY) {
        interactor.start(username, petX, petY, frisbeeX, frisbeeY);
    }

    public void moveFrisbee(double x, double y) {
        interactor.moveFrisbee(x, y);
    }

    public void update(double elapsedSeconds) {
        interactor.update(elapsedSeconds);
    }

    public void pause() {
        interactor.pause();
    }

    public void resume() {
        interactor.resume();
    }

    public void exit() {
        interactor.exit();
    }
}