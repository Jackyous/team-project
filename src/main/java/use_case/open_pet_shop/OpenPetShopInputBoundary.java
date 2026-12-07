package use_case.open_pet_shop;

/** Defines the operations available to request open pet shop. */
public interface OpenPetShopInputBoundary {
  void execute(OpenPetShopInputData inputData);
}
