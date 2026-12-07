package interface_adapter.chat_with_pet;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Keeps one chat per conversation, so users never see each other's messages and a late reply lands
 * in the chat it belongs to. Use only on the Swing thread.
 */
public class PetChatViewModel {

  private final Map<String, PetChatState> states = new HashMap<>();
  private final List<Runnable> listeners = new ArrayList<>();
  private String currentConversationId = "";

  public String getCurrentConversationId() {
    return currentConversationId;
  }

  public void showConversation(String conversationId) {
    currentConversationId = conversationId;
    notifyStateChanged();
  }

  public PetChatState getState() {
    return getState(currentConversationId);
  }

  public PetChatState getState(String conversationId) {
    return states.computeIfAbsent(conversationId, key -> new PetChatState());
  }

  public void addListener(Runnable listener) {
    listeners.add(listener);
  }

  /** Notifies registered listeners that the view state has changed. */
  public void notifyStateChanged() {
    for (Runnable listener : listeners) {
      listener.run();
    }
  }
}
