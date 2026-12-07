package use_case.chat_with_pet;

import java.io.IOException;

/** The AI service, as the chat use case sees it. */
public interface PetChatDataAccessInterface {

    /** Sends one message and returns the reply. May block for several seconds. */
    String reply(String conversationId, String persona, String message)
            throws IOException, InterruptedException;

    /** Forgets everything said in this conversation. */
    void clear(String conversationId);
}
