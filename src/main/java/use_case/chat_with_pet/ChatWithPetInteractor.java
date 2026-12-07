package use_case.chat_with_pet;

import java.io.IOException;

public class ChatWithPetInteractor implements ChatWithPetInputBoundary {

    /** Sent to the AI, never shown to the user. It makes the pet speak first. */
    static final String GREETING_PROMPT = "(Your owner has just opened the chat with you. "
            + "Start the conversation: greet them in one or two short sentences, in "
            + "character, and let your current condition show in your mood.)";

    /** Shown when the AI cannot be reached, so the pet never opens with an error. */
    static final String FALLBACK_GREETING = "Hi, owner! I'm so happy you came to see me! "
            + "(nuzzles you)";

    private final PetChatDataAccessInterface chatDataAccess;
    private final ChatWithPetOutputBoundary presenter;

    public ChatWithPetInteractor(PetChatDataAccessInterface chatDataAccess,
                                 ChatWithPetOutputBoundary presenter) {
        this.chatDataAccess = chatDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(ChatWithPetInputData input) {
        final String id = input.getConversationId();
        final String message = input.getMessage();

        try {
            String reply = chatDataAccess.reply(id, persona(input), message);
            presenter.prepareSuccessView(id, input.getPetName(), message, reply);
        } catch (IOException e) {
            presenter.prepareFailView(id, message, e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            presenter.prepareFailView(id, message, "The chat was interrupted.");
        } catch (RuntimeException e) {
            // Without this, the screen would stay on "thinking" forever.
            presenter.prepareFailView(id, message, "The chat failed: " + e.getMessage());
        }
    }

    @Override
    public void greet(ChatWithPetInputData input) {
        final String id = input.getConversationId();
        String greeting;

        try {
            greeting = chatDataAccess.reply(id, persona(input), GREETING_PROMPT);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            greeting = FALLBACK_GREETING;
        } catch (IOException | RuntimeException e) {
            // A failed greeting is not worth an error message.
            greeting = FALLBACK_GREETING;
        }
        presenter.prepareGreetingView(id, input.getPetName(), greeting);
    }

    @Override
    public void clear(String conversationId) {
        chatDataAccess.clear(conversationId);
        presenter.prepareClearedView(conversationId);
    }

    /** The role the AI plays. Edit this to change the pet's personality. */
    private String persona(ChatWithPetInputData input) {
        return "You are " + input.getPetName() + ", a " + input.getSpecies()
                + " and the user's pet. You are lively, clingy and a little proud. "
                + "Answer in the first person, briefly and casually, sometimes with a pet "
                + "sound or an action such as (nuzzles you). Call the user your owner. "
                + "Reply in the language your owner writes in. "
                + "Your current condition, each out of 10: hunger " + input.getHunger()
                + " (higher means hungrier), happiness " + input.getHappiness()
                + ", health " + input.getHealth() + ". Let it affect your mood. "
                + "Stay in character, but if the user seriously asks whether you are "
                + "an AI, answer truthfully.";
    }
}
