package use_case.purchase_pet_item;

public interface PurchasePetItemTransactionDataAccessInterface {
    int purchasePetItem(String username, String itemId, int price);

    int getPetItemQuantity(String username, String itemId);
}