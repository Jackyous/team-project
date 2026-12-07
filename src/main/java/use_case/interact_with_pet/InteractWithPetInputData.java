package use_case.interact_with_pet;

/** Carries the input values for interact with pet. */
public class InteractWithPetInputData {

  private final String username;

  public InteractWithPetInputData(String username) {
    this.username = username;
  }

  public String getUsername() {
    return username;
  }
}
