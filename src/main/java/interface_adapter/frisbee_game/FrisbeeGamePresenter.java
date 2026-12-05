package interface_adapter.frisbee_game;

import use_case.frisbee_game.FrisbeeGameOutputBoundary;
import use_case.frisbee_game.FrisbeeGameOutputData;

public class FrisbeeGamePresenter
        implements FrisbeeGameOutputBoundary {

    private final FrisbeeGameViewModel viewModel;
    private final java.util.function.Consumer<String> showReward;

    public FrisbeeGamePresenter(
            FrisbeeGameViewModel viewModel,
            java.util.function.Consumer<String> showReward) {
        this.viewModel = viewModel;
        this.showReward = showReward;
    }

    @Override
    public void presentGame(FrisbeeGameOutputData outputData) {
        FrisbeeGameState state = new FrisbeeGameState(
                outputData.getPetX(),
                outputData.getPetY(),
                outputData.getFrisbeeX(),
                outputData.getFrisbeeY(),
                outputData.isPaused(),
                outputData.isGameOver(),
                outputData.getSurvivalSeconds()
        );
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

    @Override
    public void presentReward(String message) {
        showReward.accept(message);
    }
}