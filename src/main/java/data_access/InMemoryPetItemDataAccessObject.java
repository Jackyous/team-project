package data_access;

import entity.Inventory;
import entity.Item;
import java.util.HashMap;
import java.util.Map;
import use_case.purchase_pet_item.PurchasePetItemDataAccessInterface;

/** Provides the catalogue of food and medicine available in the pet shop. */
public class InMemoryPetItemDataAccessObject implements PurchasePetItemDataAccessInterface {

  private final Map<String, Item> items = new HashMap<>();
  private final Map<String, Inventory> inventories = new HashMap<>();

  /** Creates the catalogue containing basic food and basic medicine. */
  public InMemoryPetItemDataAccessObject() {
    Item food = new Item("basic_food", "Basic Food", Item.Type.FOOD, 3, 2);

    Item medicine = new Item("basic_medicine", "Basic Medicine", Item.Type.MEDICINE, 5, 3);

    items.put(food.getId(), food);
    items.put(medicine.getId(), medicine);
  }

  @Override
  public Item findItemById(String itemId) {
    return items.get(itemId);
  }

  @Override
  public Inventory getOrCreateInventory(String username) {
    if (!inventories.containsKey(username)) {
      inventories.put(username, new Inventory(username));
    }

    return inventories.get(username);
  }

  @Override
  public void saveInventory(Inventory inventory) {
    inventories.put(inventory.getOwnerUsername(), inventory);
  }
}
