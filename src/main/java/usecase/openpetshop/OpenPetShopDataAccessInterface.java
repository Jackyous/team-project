package usecase.openpetshop;

/** Defines the data operations required for open pet shop. */
public interface OpenPetShopDataAccessInterface {
  int getPetItemQuantity(String username, String itemId);
}
