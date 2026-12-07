package use_case.open_pet_shop;

public interface OpenPetShopDataAccessInterface {
    int getPetItemQuantity(String username, String itemId);
}