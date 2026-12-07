package interface_adapter.interact_with_pet;

import interface_adapter.ViewManagerModel;
import interface_adapter.adopt_pet.AdoptPetState;
import interface_adapter.adopt_pet.AdoptPetViewModel;
import use_case.interact_with_pet.InteractWithPetOutputBoundary;
import use_case.interact_with_pet.InteractWithPetOutputData;
import java.util.function.Consumer;

public class InteractWithPetPresenter
        implements InteractWithPetOutputBoundary {

    private final AdoptPetViewModel adoptPetViewModel;
    private final InteractWithPetViewModel interactWithPetViewModel;
    private final ViewManagerModel viewManagerModel;
    private final Consumer<String> showError;

    public InteractWithPetPresenter(
            AdoptPetViewModel adoptPetViewModel,
            InteractWithPetViewModel interactWithPetViewModel,
            ViewManagerModel viewManagerModel,
            Consumer<String> showError) {
        this.adoptPetViewModel = adoptPetViewModel;
        this.interactWithPetViewModel = interactWithPetViewModel;
        this.viewManagerModel = viewManagerModel;
        this.showError = showError;
    }

    @Override
    public void prepareAdoptionView(String username) {
        AdoptPetState state = new AdoptPetState();
        state.setUsername(username);

        adoptPetViewModel.setState(state);
        adoptPetViewModel.notifyStateChanged();

        viewManagerModel.setState(AdoptPetViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareInteractionView(
            InteractWithPetOutputData outputData) {
        InteractWithPetState state = new InteractWithPetState();

        state.setPetName(outputData.getPetName());
        state.setSpecies(outputData.getSpecies());
        state.setImageUrl(outputData.getImageUrl());

        state.setHunger(outputData.getHunger());
        state.setHappiness(outputData.getHappiness());
        state.setHealth(outputData.getHealth());

        interactWithPetViewModel.setState(state);
        interactWithPetViewModel.notifyStateChanged();

        viewManagerModel.setState(InteractWithPetViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        showError.accept(errorMessage);
    }
}