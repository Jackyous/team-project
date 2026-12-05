package view;

import entity.Transaction;
import entity.TransactionDescription;
import interface_adapter.record_transaction.RecordTransactionController;
import interface_adapter.record_transaction.RecordTransactionState;
import interface_adapter.record_transaction.RecordTransactionViewModel;
import interface_adapter.record_transaction.RecordTransactionViewModelListener;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;
import javax.swing.JComponent;
import java.awt.BorderLayout;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.Component;
import java.awt.Dimension;

/**
 * The form for recording an income or expense.
 */
public class RecordTransactionView extends JPanel
        implements RecordTransactionViewModelListener {

    private final RecordTransactionViewModel recordTransactionViewModel;
    private final JTextField amountInputField = new JTextField(15);
    private final JComboBox<Transaction.Type> typeInputField =
            new JComboBox<>(Transaction.Type.values());
    private final JLabel messageLabel = new JLabel(" ");
    private final JTextArea descriptionInputField = new JTextArea(3, 30);
    private final JLabel descriptionCounter = new JLabel("0/200");
    private boolean updatingFields;
    private final JButton saveButton = new JButton("Save");
    private final JButton backButton = new JButton("Back");

    private RecordTransactionController recordTransactionController;

    public RecordTransactionView(
            RecordTransactionViewModel recordTransactionViewModel) {
        this.recordTransactionViewModel = recordTransactionViewModel;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setPreferredSize(new Dimension(550, 350));

        final JLabel title = new JLabel("Record Transaction");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        final LabelTextPanel amountPanel = new LabelTextPanel(
                new JLabel("Amount"), amountInputField);

        final JPanel typePanel = new JPanel();
        typePanel.add(new JLabel("Type"));
        typePanel.add(typeInputField);

        descriptionInputField.setLineWrap(true);
        descriptionInputField.setWrapStyleWord(true);
        descriptionInputField.getAccessibleContext().setAccessibleName("Description");
        final JLabel descriptionLabel = new JLabel("Description");
        descriptionLabel.setLabelFor(descriptionInputField);
        final JPanel descriptionHeading = new JPanel(new BorderLayout());
        descriptionHeading.add(descriptionLabel, BorderLayout.WEST);
        descriptionHeading.add(descriptionCounter, BorderLayout.EAST);
        final JPanel descriptionPanel = new JPanel(new BorderLayout(0, 5));
        descriptionPanel.add(descriptionHeading, BorderLayout.NORTH);
        descriptionPanel.add(new JScrollPane(descriptionInputField), BorderLayout.CENTER);
        descriptionPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        final JPanel messagePanel = new JPanel();
        messagePanel.add(messageLabel);

        final JPanel buttons = new JPanel();
        buttons.add(saveButton);
        buttons.add(backButton);
        saveButton.setEnabled(false);

        add(title);
        add(amountPanel);
        add(typePanel);
        add(descriptionPanel);
        add(messagePanel);
        add(buttons);
        for (JPanel panel : new JPanel[]{amountPanel, typePanel, messagePanel, buttons}) {
            panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, panel.getPreferredSize().height));
        }
        for (Component component : getComponents()) {
            ((JComponent) component).setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        descriptionInputField.getDocument().addDocumentListener(new DocumentListener() {
            private void updateDescription() {
                if (!updatingFields) {
                    recordTransactionViewModel.getState().setDescription(descriptionInputField.getText());
                }
                updateDescriptionCounter();
            }
            @Override public void insertUpdate(DocumentEvent event) { updateDescription(); }
            @Override public void removeUpdate(DocumentEvent event) { updateDescription(); }
            @Override public void changedUpdate(DocumentEvent event) { updateDescription(); }
        });

        amountInputField.getDocument().addDocumentListener(new DocumentListener() {
            private void updateAmount() {
                if (!updatingFields) {
                    recordTransactionViewModel.getState().setAmount(amountInputField.getText());
                }
            }

            @Override
            public void insertUpdate(DocumentEvent event) {
                updateAmount();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                updateAmount();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                updateAmount();
            }
        });

        typeInputField.addActionListener(event -> {
            if (!updatingFields) {
                recordTransactionViewModel.getState().setType(
                        (Transaction.Type) typeInputField.getSelectedItem());
            }
        });

        saveButton.addActionListener(event -> {
            final RecordTransactionState state = recordTransactionViewModel.getState();
            recordTransactionController.execute(state.getAmount(), state.getType(), state.getDescription());
        });

        this.recordTransactionViewModel.addListener(this);
        stateChanged();

        KeyShortcuts.bindEscape(this, backButton);
        KeyShortcuts.bindEnter(this, saveButton);
    }

    @Override
    public void stateChanged() {
        final RecordTransactionState state = recordTransactionViewModel.getState();

        updatingFields = true;
        try {
            if (!amountInputField.getText().equals(state.getAmount())) {
                amountInputField.setText(state.getAmount());
            }
            if (!descriptionInputField.getText().equals(state.getDescription())) {
                descriptionInputField.setText(state.getDescription());
            }
            typeInputField.setSelectedItem(state.getType());
        } finally {
            updatingFields = false;
        }
        updateDescriptionCounter();

        if (state.getError() != null) {
            view.settings.ThemeManager.setMessageColor(
                    messageLabel, "App.error");
            messageLabel.setText(state.getError());
        }
        else {
            view.settings.ThemeManager.setMessageColor(
                    messageLabel, "App.success");
            messageLabel.setText(state.getSuccessMessage() == null
                    ? " " : state.getSuccessMessage());
        }
    }

    private void updateDescriptionCounter() {
        int count = TransactionDescription.length(descriptionInputField.getText());
        descriptionCounter.setText(count + "/" + TransactionDescription.MAX_LENGTH);
        view.settings.ThemeManager.setMessageColor(descriptionCounter,
                count > TransactionDescription.MAX_LENGTH ? "App.error" : "Label.foreground");
    }

    public void setRecordTransactionController(
            RecordTransactionController recordTransactionController) {
        this.recordTransactionController = recordTransactionController;
        saveButton.setEnabled(recordTransactionController != null);
    }

    public void setBackAction(Runnable action) {
        backButton.addActionListener(event -> action.run());
    }
}
