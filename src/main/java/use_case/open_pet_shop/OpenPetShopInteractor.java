package use_case.open_pet_shop;

import java.io.UncheckedIOException;

/** Coordinates the business rules and data access for open pet shop. */
public class OpenPetShopInteractor implements OpenPetShopInputBoundary {

  private final OpenPetShopDataAccessInterface itemDataAccess;
  private final OpenPetShopCoinDataAccessInterface coinDataAccess;
  private final OpenPetShopOutputBoundary presenter;

  /** Connects the dependencies used by the open pet shop use case. */
  public OpenPetShopInteractor(
      OpenPetShopDataAccessInterface itemDataAccess,
      OpenPetShopCoinDataAccessInterface coinDataAccess,
      OpenPetShopOutputBoundary presenter) {
    this.itemDataAccess = itemDataAccess;
    this.coinDataAccess = coinDataAccess;
    this.presenter = presenter;
  }

  @Override
  public void execute(OpenPetShopInputData inputData) {
    String username = inputData.getUsername();

    if (username == null || username.isBlank()) {
      presenter.prepareFailView("Please log in first.");
      return;
    }

    OpenPetShopOutputData outputData;

    try {
      outputData =
          new OpenPetShopOutputData(
              username,
              coinDataAccess.getCoinBalance(username),
              itemDataAccess.getPetItemQuantity(username, "basic_food"),
              itemDataAccess.getPetItemQuantity(username, "basic_medicine"));
    } catch (IllegalArgumentException | IllegalStateException exception) {
      presenter.prepareFailView(exception.getMessage());
      return;
    } catch (UncheckedIOException exception) {
      presenter.prepareFailView("Could not load the shop. Please try again.");
      return;
    }

    presenter.prepareSuccessView(outputData);
  }
}
