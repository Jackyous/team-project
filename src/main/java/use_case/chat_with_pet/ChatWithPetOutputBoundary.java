package use_case.chat_with_pet;

/** Defines how chat with pet results are delivered to the presentation layer. */
public interface ChatWithPetOutputBoundary {
  void prepareSuccessView(String conversationId, String petName, String message, String reply);

  void prepareGreetingView(String conversationId, String petName, String greeting);

  void prepareFailView(String conversationId, String message, String errorMessage);

  void prepareClearedView(String conversationId);
}
