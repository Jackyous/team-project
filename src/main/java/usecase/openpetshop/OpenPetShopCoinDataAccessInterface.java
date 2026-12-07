package usecase.openpetshop;

/** Defines the data operations required for open pet shop coin. */
public interface OpenPetShopCoinDataAccessInterface {
  int getCoinBalance(String userId);
}
