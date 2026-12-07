package interface_adapter.use_pet_item;

import interface_adapter.interact_with_pet.InteractWithPetState;
import interface_adapter.interact_with_pet.InteractWithPetViewModel;
import use_case.use_pet_item.UsePetItemOutputBoundary;
import use_case.use_pet_item.UsePetItemOutputData;

public class UsePetItemPresenter implements UsePetItemOutputBoundary {

    private final InteractWithPetViewModel viewModel;

    public UsePetItemPresenter(InteractWithPetViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(UsePetItemOutputData outputData) {
        InteractWithPetState state = viewModel.getState();

        state.setHunger(outputData.getHunger());
        state.setHappiness(outputData.getHappiness());
        state.setHealth(outputData.getHealth());
        state.setErrorMessage("");

        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        InteractWithPetState state = viewModel.getState();

        state.setErrorMessage(errorMessage);

        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }
}