package interfaceadapter.getpetpicture;

import interfaceadapter.adoptpet.AdoptPetState;
import interfaceadapter.adoptpet.AdoptPetViewModel;
import usecase.getpetpicture.GetPetPictureOutputBoundary;

/** Converts get pet picture results into state for the view. */
public class GetPetPicturePresenter implements GetPetPictureOutputBoundary {

  private final AdoptPetViewModel adoptPetViewModel;

  public GetPetPicturePresenter(AdoptPetViewModel adoptPetViewModel) {
    this.adoptPetViewModel = adoptPetViewModel;
  }

  @Override
  public void prepareSuccessView(String imageUrl) {
    AdoptPetState state = adoptPetViewModel.getState();

    state.setImageUrl(imageUrl);
    state.setErrorMessage("");
    state.setLoading(false);

    adoptPetViewModel.notifyStateChanged();
  }

  @Override
  public void prepareFailView(String errorMessage) {
    AdoptPetState state = adoptPetViewModel.getState();

    state.setImageUrl("");
    state.setErrorMessage(errorMessage);
    state.setLoading(false);

    adoptPetViewModel.notifyStateChanged();
  }
}
