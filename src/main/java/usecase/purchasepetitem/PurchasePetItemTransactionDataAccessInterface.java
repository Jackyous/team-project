package usecase.purchasepetitem;

/** Defines the data operations required for purchase pet item transaction. */
public interface PurchasePetItemTransactionDataAccessInterface {
  int purchasePetItem(String username, String itemId, int price);

  int getPetItemQuantity(String username, String itemId);
}
