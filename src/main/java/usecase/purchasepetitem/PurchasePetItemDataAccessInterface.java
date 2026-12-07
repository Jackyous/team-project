package usecase.purchasepetitem;

import entity.Inventory;
import entity.Item;

/** Defines the data operations required for purchase pet item. */
public interface PurchasePetItemDataAccessInterface {
  Item findItemById(String itemId);

  Inventory getOrCreateInventory(String username);

  void saveInventory(Inventory inventory);
}
