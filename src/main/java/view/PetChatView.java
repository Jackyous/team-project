package view;

import interface_adapter.chat_with_pet.PetChatState;
import interface_adapter.chat_with_pet.PetChatViewModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/** Displays the pet chat screen and handles its user interactions. */
public class PetChatView extends JPanel {

  private final PetChatViewModel viewModel;
  private final JTextArea transcriptArea = new JTextArea(7, 32);
  private final JTextField inputField = new JTextField();
  private final JButton sendButton = new JButton("Send");
  private final JButton clearButton = new JButton("Clear");
  private final JLabel statusLabel = new JLabel(" ");

  /** Builds the screen and connects its view-model notifications. */
  public PetChatView(PetChatViewModel viewModel) {
    super(new BorderLayout(4, 4));
    this.viewModel = viewModel;
    setBorder(BorderFactory.createTitledBorder("Chat with your pet"));

    transcriptArea.setEditable(false);
    transcriptArea.setLineWrap(true);
    transcriptArea.setWrapStyleWord(true);

    JPanel buttons = new JPanel(new GridLayout(1, 2, 4, 0));
    buttons.add(sendButton);
    buttons.add(clearButton);

    JPanel inputRow = new JPanel(new BorderLayout(4, 0));
    inputRow.add(inputField, BorderLayout.CENTER);
    inputRow.add(buttons, BorderLayout.EAST);

    JPanel bottom = new JPanel(new BorderLayout());
    bottom.add(inputRow, BorderLayout.NORTH);
    bottom.add(statusLabel, BorderLayout.SOUTH);

    add(new JScrollPane(transcriptArea), BorderLayout.CENTER);
    add(bottom, BorderLayout.SOUTH);

    viewModel.addListener(this::refresh);
    refresh();

    KeyShortcuts.bindLetter(this, KeyEvent.VK_C, clearButton);
  }

  /** The action receives the trimmed, non-empty message. Enter also sends. */
  public void setSendAction(Consumer<String> action) {
    Runnable send =
        () -> {
          String message = inputField.getText().trim();
          if (!message.isEmpty() && sendButton.isEnabled()) {
            inputField.setText("");
            action.accept(message);
          }
        };
    sendButton.addActionListener(event -> send.run());
    inputField.addActionListener(event -> send.run());
  }

  public void setClearAction(Runnable action) {
    clearButton.addActionListener(event -> action.run());
  }

  private void refresh() {
    PetChatState state = viewModel.getState();
    boolean waiting = !state.getPendingMessage().isEmpty() || state.isGreetingPending();

    String text = state.getTranscript();
    if (waiting) {
      text += "You: " + state.getPendingMessage() + "\n";
    }
    transcriptArea.setText(text);
    transcriptArea.setCaretPosition(transcriptArea.getDocument().getLength());

    // Give a failed message back so it can be sent again.
    if (!state.getFailedMessage().isEmpty() && inputField.getText().isEmpty()) {
      inputField.setText(state.getFailedMessage());
      state.setFailedMessage("");
    }

    sendButton.setEnabled(!waiting);
    clearButton.setEnabled(!waiting);

    String status = waiting ? "Your pet is thinking..." : state.getErrorMessage();
    statusLabel.setText(status.isEmpty() ? " " : status);
  }
}
