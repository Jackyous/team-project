package use_case.chat_with_pet;

/** Defines the operations available to request chat with pet. */
public interface ChatWithPetInputBoundary {
  void execute(ChatWithPetInputData inputData);

  /** The pet speaks first. The message in the input data is ignored. */
  void greet(ChatWithPetInputData inputData);

  void clear(String conversationId);
}
