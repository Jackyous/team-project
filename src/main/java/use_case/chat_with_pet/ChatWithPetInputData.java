package use_case.chat_with_pet;

/** Carries the input values for chat with pet. */
public class ChatWithPetInputData {

  private final String conversationId;
  private final String petName;
  private final String species;
  private final int hunger;
  private final int happiness;
  private final int health;
  private final String message;

  /** Creates a chat with pet input data value from the supplied fields. */
  public ChatWithPetInputData(
      String conversationId,
      String petName,
      String species,
      int hunger,
      int happiness,
      int health,
      String message) {
    this.conversationId = conversationId;
    this.petName = petName;
    this.species = species;
    this.hunger = hunger;
    this.happiness = happiness;
    this.health = health;
    this.message = message;
  }

  public String getConversationId() {
    return conversationId;
  }

  public String getPetName() {
    return petName;
  }

  public String getSpecies() {
    return species;
  }

  public int getHunger() {
    return hunger;
  }

  public int getHappiness() {
    return happiness;
  }

  public int getHealth() {
    return health;
  }

  public String getMessage() {
    return message;
  }
}
