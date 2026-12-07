package use_case.frisbee_game;

import entity.FrisbeeGame;
import entity.Pet;
import java.io.UncheckedIOException;

public class FrisbeeGameInteractor
        implements FrisbeeGameInputBoundary {

    private final FrisbeeGameOutputBoundary presenter;
    private FrisbeeGame game;
    private String username;
    private final FrisbeeGameDataAccessInterface petDataAccess;
    private boolean rewardHandled;

    public FrisbeeGameInteractor(
            FrisbeeGameDataAccessInterface petDataAccess,
            FrisbeeGameOutputBoundary presenter) {
        this.petDataAccess = petDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void start(String username, double petX, double petY,
                      double frisbeeX, double frisbeeY) {
        rewardHandled = false;
        this.username = username;
        game = new FrisbeeGame(petX, petY, frisbeeX, frisbeeY);
        present();
    }

    @Override
    public void moveFrisbee(double x, double y) {
        if (game == null) {
            return;
        }

        game.moveFrisbee(x, y);
        present();
    }

    @Override
    public void update(double elapsedSeconds) {
        if (game == null) {
            return;
        }

        game.update(elapsedSeconds);
        present();
    }

    @Override
    public void pause() {
        if (game == null) {
            return;
        }

        game.pause();
        present();
    }

    @Override
    public void resume() {
        if (game == null) {
            return;
        }

        game.resume();
        present();
    }

    @Override
    public void exit() {
        // Discard this round without awarding a reward.
        game = null;
    }

    private void awardRewardIfFinished() {
        if (game == null || !game.isGameOver() || rewardHandled) {
            return;
        }

        // Prevent further updates from awarding this round again.
        rewardHandled = true;

        int reward = game.getHappinessReward();

        if (reward == 0) {
            presenter.presentReward(
                    "Round finished! Survive at least 30 seconds "
                            + "to earn happiness.");
            return;
        }

        try {
            Pet pet = petDataAccess.findByOwnerUsername(username);

            if (pet == null) {
                presenter.presentReward(
                        "Could not award happiness: your pet was not found.");
                return;
            }

            int previousHappiness = pet.getHappiness();

            pet.play(reward);
            petDataAccess.save(pet);

            int gained = pet.getHappiness() - previousHappiness;

            presenter.presentReward(
                    "Happiness +" + gained
                            + "\nCurrent happiness: "
                            + pet.getHappiness() + "/10");
        }
        catch (UncheckedIOException | IllegalStateException exception) {
            presenter.presentReward(
                    "Could not save your pet's reward. "
                            + "The reward was not confirmed.");
        }
    }

    private void present() {
        presenter.presentGame(new FrisbeeGameOutputData(
                game.getPetX(),
                game.getPetY(),
                game.getFrisbeeX(),
                game.getFrisbeeY(),
                game.isPaused(),
                game.isGameOver(),
                game.getSurvivalSeconds()
        ));
        awardRewardIfFinished();
    }
}