package use_case.use_pet_item;

/** Carries the input values for use pet item. */
public class UsePetItemInputData {
  private final String username;
  private final String itemId;

  public UsePetItemInputData(String username, String itemId) {
    this.username = username;
    this.itemId = itemId;
  }

  public String getUsername() {
    return username;
  }

  public String getItemId() {
    return itemId;
  }
}
