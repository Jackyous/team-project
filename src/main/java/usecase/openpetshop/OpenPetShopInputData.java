package usecase.openpetshop;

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
