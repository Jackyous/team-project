package use_case.open_pet_shop;

/** Defines the data operations required for open pet shop. */
public interface OpenPetShopDataAccessInterface {
  int getPetItemQuantity(String username, String itemId);
}
