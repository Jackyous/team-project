package interface_adapter.chat_with_pet;

import use_case.chat_with_pet.ChatWithPetInputBoundary;
import use_case.chat_with_pet.ChatWithPetInputData;

/** Converts view requests into chat with pet use-case calls. */
public class ChatWithPetController {

  private final ChatWithPetInputBoundary interactor;

  public ChatWithPetController(ChatWithPetInputBoundary interactor) {
    this.interactor = interactor;
  }

  /** Builds the request data and invokes the chat with pet use case. */
  public void execute(
      String conversationId,
      String petName,
      String species,
      int hunger,
      int happiness,
      int health,
      String message) {
    interactor.execute(
        new ChatWithPetInputData(
            conversationId, petName, species, hunger, happiness, health, message));
  }

  public void greet(
      String conversationId,
      String petName,
      String species,
      int hunger,
      int happiness,
      int health) {
    interactor.greet(
        new ChatWithPetInputData(conversationId, petName, species, hunger, happiness, health, ""));
  }

  public void clear(String conversationId) {
    interactor.clear(conversationId);
  }
}
