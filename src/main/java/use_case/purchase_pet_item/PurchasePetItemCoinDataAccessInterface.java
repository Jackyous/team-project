package use_case.purchase_pet_item;

/** Defines the data operations required for purchase pet item coin. */
public interface PurchasePetItemCoinDataAccessInterface {
  int getCoinBalance(String userId);

  int spendCoins(String userId, int amount);
}
