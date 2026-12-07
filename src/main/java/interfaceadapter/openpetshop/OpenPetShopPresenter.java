package interfaceadapter.openpetshop;

import interfaceadapter.ViewManagerModel;
import interfaceadapter.petshop.PetShopState;
import interfaceadapter.petshop.PetShopViewModel;
import java.util.function.Consumer;
import usecase.openpetshop.OpenPetShopOutputBoundary;
import usecase.openpetshop.OpenPetShopOutputData;

/** Converts open pet shop results into state for the view. */
public class OpenPetShopPresenter implements OpenPetShopOutputBoundary {

  private final PetShopViewModel petShopViewModel;
  private final ViewManagerModel viewManagerModel;
  private final Consumer<String> showError;

  /** Connects the view models updated by this presenter. */
  public OpenPetShopPresenter(
      PetShopViewModel petShopViewModel,
      ViewManagerModel viewManagerModel,
      Consumer<String> showError) {
    this.petShopViewModel = petShopViewModel;
    this.viewManagerModel = viewManagerModel;
    this.showError = showError;
  }

  @Override
  public void prepareSuccessView(OpenPetShopOutputData outputData) {
    PetShopState state = new PetShopState();

    state.setUsername(outputData.getUsername());
    state.setCoinBalance(outputData.getCoinBalance());
    state.setFoodQuantity(outputData.getFoodQuantity());
    state.setMedicineQuantity(outputData.getMedicineQuantity());

    petShopViewModel.setState(state);
    petShopViewModel.notifyStateChanged();

    viewManagerModel.setState(PetShopViewModel.VIEW_NAME);
    viewManagerModel.notifyViewChanged();
  }

  @Override
  public void prepareFailView(String errorMessage) {
    showError.accept(errorMessage);
  }
}
