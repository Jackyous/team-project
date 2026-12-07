package interfaceadapter.usepetitem;

import interfaceadapter.interactwithpet.InteractWithPetState;
import interfaceadapter.interactwithpet.InteractWithPetViewModel;
import usecase.usepetitem.UsePetItemOutputBoundary;
import usecase.usepetitem.UsePetItemOutputData;

/** Converts use pet item results into state for the view. */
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
