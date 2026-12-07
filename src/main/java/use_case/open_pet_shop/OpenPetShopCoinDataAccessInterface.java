package use_case.open_pet_shop;

/** Defines the data operations required for open pet shop coin. */
public interface OpenPetShopCoinDataAccessInterface {
  int getCoinBalance(String userId);
}
