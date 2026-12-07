package usecase.purchasepetitem;

/** Defines the data operations required for purchase pet item coin. */
public interface PurchasePetItemCoinDataAccessInterface {
  int getCoinBalance(String userId);

  int spendCoins(String userId, int amount);
}
