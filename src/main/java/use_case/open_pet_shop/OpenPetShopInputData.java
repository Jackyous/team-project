package use_case.open_pet_shop;

/** Carries the input values for open pet shop. */
public class OpenPetShopInputData {
  private final String username;

  public OpenPetShopInputData(String username) {
    this.username = username;
  }

  public String getUsername() {
    return username;
  }
}
