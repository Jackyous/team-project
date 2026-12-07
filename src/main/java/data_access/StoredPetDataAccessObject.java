package data_access;

import entity.Item;
import entity.Pet;
import java.time.Clock;
import use_case.adopt_pet.AdoptPetDataAccessInterface;
import use_case.frisbee_game.FrisbeeGameDataAccessInterface;
import use_case.interact_with_pet.PetDataAccessInterface;
import use_case.purchase_pet_item.PurchasePetItemDataAccessInterface;
import use_case.use_pet_item.UsePetItemDataAccessInterface;

/** Adapts the shared financial store and item catalogue to pet use cases. */
public class StoredPetDataAccessObject
    implements PetDataAccessInterface,
        AdoptPetDataAccessInterface,
        UsePetItemDataAccessInterface,
        FrisbeeGameDataAccessInterface {

  private final FileBudgetDataAccessObject store;
  private final PurchasePetItemDataAccessInterface itemCatalogue;
  private final Clock clock;

  /** Creates a stored pet data access object with the supplied configuration. */
  public StoredPetDataAccessObject(
      FileBudgetDataAccessObject store,
      PurchasePetItemDataAccessInterface itemCatalogue,
      Clock clock) {
    this.store = store;
    this.itemCatalogue = itemCatalogue;
    this.clock = clock;
  }

  @Override
  public Pet findByOwnerUsername(String username) {
    return store.getUpdatedPet(username, clock.instant());
  }

  @Override
  public void save(Pet pet) {
    store.savePet(pet);
  }

  @Override
  public Item findItemById(String itemId) {
    return itemCatalogue.findItemById(itemId);
  }

  @Override
  public int getPetItemQuantity(String username, String itemId) {
    return store.getPetItemQuantity(username, itemId);
  }

  @Override
  public int savePetAndConsumeItem(Pet updatedPet, String itemId) {
    return store.savePetAndConsumeItem(updatedPet, itemId);
  }
}
