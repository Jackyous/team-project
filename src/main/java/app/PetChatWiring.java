package app;

import data_access.GeminiPetChatDataAccessObject;
import interface_adapter.chat_with_pet.ChatWithPetController;
import interface_adapter.chat_with_pet.ChatWithPetPresenter;
import interface_adapter.chat_with_pet.PetChatState;
import interface_adapter.chat_with_pet.PetChatViewModel;
import interface_adapter.interact_with_pet.InteractWithPetState;
import interface_adapter.interact_with_pet.InteractWithPetViewModel;
import use_case.chat_with_pet.ChatWithPetInteractor;
import use_case.chat_with_pet.ChatWithPetOutputBoundary;
import use_case.chat_with_pet.PetChatDataAccessInterface;
import view.InteractWithPetView;
import view.PetChatView;

import javax.swing.*;
import java.util.function.Supplier;

/** Builds the pet chat and attaches it to the pet screen. */
final class PetChatWiring {

    private PetChatWiring() {
    }

    static void install(InteractWithPetView petView,
                        InteractWithPetViewModel petViewModel,
                        Supplier<String> username) {
        // The key comes from the environment, never from the source code.
        install(petView, petViewModel, username,
                new GeminiPetChatDataAccessObject(System.getenv("GEMINI_API_KEY")));
    }

    // Package visibility allows tests to supply a fake AI service.
    static void install(InteractWithPetView petView,
                        InteractWithPetViewModel petViewModel,
                        Supplier<String> username,
                        PetChatDataAccessInterface dataAccess) {
        PetChatViewModel chatViewModel = new PetChatViewModel();
        PetChatView chatView = new PetChatView(chatViewModel);
        ChatWithPetPresenter presenter = new ChatWithPetPresenter(chatViewModel);

        // The AI call runs in the background; screen updates go back to Swing's thread.
        ChatWithPetOutputBoundary uiOutput = new ChatWithPetOutputBoundary() {
            @Override
            public void prepareSuccessView(String id, String petName,
                                           String message, String reply) {
                SwingUtilities.invokeLater(
                        () -> presenter.prepareSuccessView(id, petName, message, reply));
            }

            @Override
            public void prepareGreetingView(String id, String petName, String greeting) {
                SwingUtilities.invokeLater(
                        () -> presenter.prepareGreetingView(id, petName, greeting));
            }

            @Override
            public void prepareFailView(String id, String message, String errorMessage) {
                SwingUtilities.invokeLater(
                        () -> presenter.prepareFailView(id, message, errorMessage));
            }

            @Override
            public void prepareClearedView(String id) {
                SwingUtilities.invokeLater(() -> presenter.prepareClearedView(id));
            }
        };

        ChatWithPetController controller = new ChatWithPetController(
                new ChatWithPetInteractor(dataAccess, uiOutput));

        // Switch chats whenever the pet screen shows a different user or pet,
        // and let the pet speak first in a chat that has not started yet.
        petViewModel.addListener(() -> {
            String id = conversationId(username.get(), petViewModel.getState());
            if (!id.equals(chatViewModel.getCurrentConversationId())) {
                chatViewModel.showConversation(id);
            }
            startConversation(chatViewModel, controller, petViewModel, id);
        });

        chatView.setSendAction(message -> {
            InteractWithPetState pet = petViewModel.getState();
            String id = conversationId(username.get(), pet);
            String petName = pet.getPetName();
            String species = pet.getSpecies();
            int hunger = pet.getHunger();
            int happiness = pet.getHappiness();
            int health = pet.getHealth();

            chatViewModel.getState(id).setPendingMessage(message);
            chatViewModel.getState(id).setErrorMessage("");
            chatViewModel.showConversation(id);

            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() {
                    controller.execute(id, petName, species,
                            hunger, happiness, health, message);
                    return null;
                }
            }.execute();
        });

        // Clearing starts a new conversation, so the pet speaks first again.
        chatView.setClearAction(() -> {
            String id = chatViewModel.getCurrentConversationId();
            controller.clear(id);
            chatViewModel.getState(id).setGreeted(false);
            startConversation(chatViewModel, controller, petViewModel, id);
        });

        petView.addChatPanel(chatView);
    }

    /** Asks the pet to greet, once per conversation. Call on Swing's thread. */
    private static void startConversation(PetChatViewModel chatViewModel,
                                          ChatWithPetController controller,
                                          InteractWithPetViewModel petViewModel,
                                          String id) {
        InteractWithPetState pet = petViewModel.getState();
        PetChatState chat = chatViewModel.getState(id);

        // The pet screen can report a state before it has a pet to show.
        if (pet.getPetName() == null || pet.getPetName().isBlank() || chat.isGreeted()) {
            return;
        }
        chat.setGreeted(true);
        chat.setGreetingPending(true);
        chatViewModel.notifyStateChanged();

        String petName = pet.getPetName();
        String species = pet.getSpecies();
        int hunger = pet.getHunger();
        int happiness = pet.getHappiness();
        int health = pet.getHealth();

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                controller.greet(id, petName, species, hunger, happiness, health);
                return null;
            }
        }.execute();
    }

    private static String conversationId(String username, InteractWithPetState pet) {
        return username + "/" + pet.getPetName();
    }
}
