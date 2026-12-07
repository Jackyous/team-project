package use_case.chat_with_pet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatWithPetInteractorTest {

    /** A pretend AI service. Nothing here touches the internet. */
    private static class FakeChat implements PetChatDataAccessInterface {
        String reply = "Woof!";
        Exception failure;
        final List<String> conversationIds = new ArrayList<>();
        final List<String> personas = new ArrayList<>();
        final List<String> messages = new ArrayList<>();
        final List<String> cleared = new ArrayList<>();

        @Override
        public String reply(String conversationId, String persona, String message)
                throws IOException, InterruptedException {
            conversationIds.add(conversationId);
            personas.add(persona);
            messages.add(message);
            if (failure instanceof IOException) {
                throw (IOException) failure;
            }
            if (failure instanceof InterruptedException) {
                throw (InterruptedException) failure;
            }
            if (failure instanceof RuntimeException) {
                throw (RuntimeException) failure;
            }
            return reply;
        }

        @Override
        public void clear(String conversationId) {
            cleared.add(conversationId);
        }
    }

    /** Remembers what the interactor told the screen. */
    private static class RecordingPresenter implements ChatWithPetOutputBoundary {
        final List<String> successes = new ArrayList<>();
        final List<String> greetings = new ArrayList<>();
        final List<String> failures = new ArrayList<>();
        final List<String> clears = new ArrayList<>();

        @Override
        public void prepareSuccessView(String conversationId, String petName,
                                       String message, String reply) {
            successes.add(String.join("|", conversationId, petName, message, reply));
        }

        @Override
        public void prepareGreetingView(String conversationId, String petName,
                                        String greeting) {
            greetings.add(String.join("|", conversationId, petName, greeting));
        }

        @Override
        public void prepareFailView(String conversationId, String message,
                                    String errorMessage) {
            failures.add(String.join("|", conversationId, message, errorMessage));
        }

        @Override
        public void prepareClearedView(String conversationId) {
            clears.add(conversationId);
        }
    }

    private FakeChat chat;
    private RecordingPresenter presenter;
    private ChatWithPetInteractor interactor;

    @BeforeEach
    void setUp() {
        chat = new FakeChat();
        presenter = new RecordingPresenter();
        interactor = new ChatWithPetInteractor(chat, presenter);
    }

    private static ChatWithPetInputData input(String message) {
        return new ChatWithPetInputData("alice/Mochi", "Mochi", "cat", 6, 8, 10, message);
    }

    @Test
    void executeShowsTheReply() {
        interactor.execute(input("Hello"));

        assertEquals(List.of("alice/Mochi|Mochi|Hello|Woof!"), presenter.successes);
        assertTrue(presenter.failures.isEmpty());
        assertEquals(List.of("Hello"), chat.messages);
        assertEquals(List.of("alice/Mochi"), chat.conversationIds);
    }

    @Test
    void executeTellsTheAiAboutThePet() {
        interactor.execute(input("Hello"));

        String persona = chat.personas.get(0);
        assertTrue(persona.contains("Mochi"));
        assertTrue(persona.contains("cat"));
        assertTrue(persona.contains("hunger 6"));
        assertTrue(persona.contains("happiness 8"));
        assertTrue(persona.contains("health 10"));
    }

    @Test
    void executeShowsTheServiceErrorAndKeepsTheMessage() {
        chat.failure = new IOException("The model is busy. Try again soon.");

        interactor.execute(input("Hello"));

        assertEquals(List.of("alice/Mochi|Hello|The model is busy. Try again soon."),
                presenter.failures);
        assertTrue(presenter.successes.isEmpty());
    }

    @Test
    void executeReportsAnInterruptionAndKeepsTheInterruptFlag() {
        chat.failure = new InterruptedException();

        interactor.execute(input("Hello"));

        try {
            assertEquals(List.of("alice/Mochi|Hello|The chat was interrupted."),
                    presenter.failures);
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted(); // Do not leak the flag into other tests.
        }
    }

    @Test
    void executeReportsUnexpectedErrorsInsteadOfFreezingTheScreen() {
        chat.failure = new IllegalStateException("boom");

        interactor.execute(input("Hello"));

        assertEquals(List.of("alice/Mochi|Hello|The chat failed: boom"), presenter.failures);
    }

    @Test
    void greetShowsWhatThePetSays() {
        chat.reply = "Hi owner! (nuzzles you)";

        interactor.greet(input(""));

        assertEquals(List.of("alice/Mochi|Mochi|Hi owner! (nuzzles you)"), presenter.greetings);
        assertTrue(presenter.successes.isEmpty());
        assertTrue(presenter.failures.isEmpty());
    }

    @Test
    void greetAsksTheAiToSpeakFirstWithoutUsingTheUsersMessage() {
        interactor.greet(input("this must be ignored"));

        assertEquals(List.of(ChatWithPetInteractor.GREETING_PROMPT), chat.messages);
        assertTrue(chat.personas.get(0).contains("Mochi"));
        assertTrue(chat.personas.get(0).contains("hunger 6"));
    }

    @Test
    void greetFallsBackToAFriendlyHelloWhenTheServiceFails() {
        chat.failure = new IOException("The model is busy. Try again soon.");

        interactor.greet(input(""));

        assertEquals(List.of("alice/Mochi|Mochi|" + ChatWithPetInteractor.FALLBACK_GREETING),
                presenter.greetings);
        assertTrue(presenter.failures.isEmpty(), "A failed greeting must not show an error.");
    }

    @Test
    void greetFallsBackOnUnexpectedErrorsToo() {
        chat.failure = new IllegalStateException("boom");

        interactor.greet(input(""));

        assertEquals(1, presenter.greetings.size());
        assertTrue(presenter.failures.isEmpty());
    }

    @Test
    void greetFallsBackWhenInterruptedAndKeepsTheInterruptFlag() {
        chat.failure = new InterruptedException();

        interactor.greet(input(""));

        try {
            assertEquals(1, presenter.greetings.size());
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }

    @Test
    void clearForgetsTheConversationAndTellsTheScreen() {
        interactor.clear("alice/Mochi");

        assertEquals(List.of("alice/Mochi"), chat.cleared);
        assertEquals(List.of("alice/Mochi"), presenter.clears);
        assertFalse(presenter.clears.isEmpty());
    }
}
