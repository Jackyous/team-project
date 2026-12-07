package interface_adapter.chat_with_pet;

import use_case.chat_with_pet.ChatWithPetOutputBoundary;

public class ChatWithPetPresenter implements ChatWithPetOutputBoundary {

    private final PetChatViewModel viewModel;

    public ChatWithPetPresenter(PetChatViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(String conversationId, String petName,
                                   String message, String reply) {
        PetChatState state = viewModel.getState(conversationId);
        state.appendLine("You: " + message);
        state.appendLine(petName + ": " + reply);
        state.setPendingMessage("");
        state.setFailedMessage("");
        state.setErrorMessage("");
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareGreetingView(String conversationId, String petName, String greeting) {
        PetChatState state = viewModel.getState(conversationId);
        state.appendLine(petName + ": " + greeting);
        state.setGreetingPending(false);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String conversationId, String message, String errorMessage) {
        PetChatState state = viewModel.getState(conversationId);
        state.setPendingMessage("");
        state.setFailedMessage(message);
        state.setErrorMessage(errorMessage);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareClearedView(String conversationId) {
        PetChatState state = viewModel.getState(conversationId);
        state.clearTranscript();
        state.setFailedMessage("");
        state.setErrorMessage("");
        viewModel.notifyStateChanged();
    }
}
