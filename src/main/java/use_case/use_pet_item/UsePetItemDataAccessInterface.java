package use_case.use_pet_item;

import entity.Item;
import entity.Pet;

/** Defines the data operations required for use pet item. */
public interface UsePetItemDataAccessInterface {
  Pet findByOwnerUsername(String username);

  Item findItemById(String itemId);

  int getPetItemQuantity(String username, String itemId);

  /**
   * Saves the updated pet and consumes one owned item together.
   *
   * @return the remaining quantity of that item
   */
  int savePetAndConsumeItem(Pet updatedPet, String itemId);
}
