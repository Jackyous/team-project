package view;

import java.awt.Color;
import java.awt.Component;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JScrollPane;

import interface_adapter.set_budget.SetBudgetController;
import interface_adapter.set_budget.SetBudgetState;
import interface_adapter.set_budget.SetBudgetViewModel;
import interface_adapter.set_budget.SetBudgetViewModelListener;
import interface_adapter.set_budget.SetBudgetCategoryRow;

/**
 * The View for setting the daily budget and wallet balance.
 */
public class SetBudgetView extends JPanel implements SetBudgetViewModelListener {

    private final SetBudgetViewModel setBudgetViewModel;
    private SetBudgetController setBudgetController;
    private Runnable showLoggedIn;

    private final JLabel dateLabel = new JLabel();
    private final JTextField dailyLimitField = new JTextField(10);
    private final JTextField balanceField = new JTextField(10);
    private final JLabel messageLabel = new JLabel(" ");
    private final JLabel balanceHint = new JLabel();
    private final JTextField categoryNameField = new JTextField(10);
    private final JTextField categoryAmountField = new JTextField(6);
    private final DefaultListModel<String> categoryListModel = new DefaultListModel<>();
    private final JList<String> categoryList = new JList<>(categoryListModel);

    public SetBudgetView(SetBudgetViewModel setBudgetViewModel) {
        this.setBudgetViewModel = setBudgetViewModel;
        this.setBudgetViewModel.addListener(this);

        final JLabel title = new JLabel("Set Budget and Balance");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        dateLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        final LabelTextPanel limitInfo = new LabelTextPanel(new JLabel("Set Daily budget"), dailyLimitField);
        final LabelTextPanel balanceInfo = new LabelTextPanel(new JLabel("Starting balance (first setup only)"), balanceField);

        final JButton save = new JButton("Save");
        final JButton back = new JButton("Back");
        final JPanel buttons = new JPanel();
        buttons.add(save);
        buttons.add(back);

        onTextChange(dailyLimitField, () ->
                setBudgetViewModel.getState().setDailyLimit(dailyLimitField.getText()));
        onTextChange(balanceField, () ->
                setBudgetViewModel.getState().setBalance(balanceField.getText()));

        final JButton addCategory = new JButton("Add category");
        final JButton removeCategory = new JButton("Remove selected");

        final JPanel categoryInput = new JPanel();
        categoryInput.add(new JLabel("Category"));
        categoryInput.add(categoryNameField);
        categoryInput.add(new JLabel("Daily amount"));
        categoryInput.add(categoryAmountField);
        categoryInput.add(addCategory);

        categoryList.setVisibleRowCount(4);
        final JScrollPane categoryScroll = new JScrollPane(categoryList);
        categoryScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        addCategory.addActionListener(evt -> addPendingCategory());
        removeCategory.addActionListener(evt -> removeSelectedCategory());

        save.addActionListener(evt -> {
            addPendingCategory();
            final SetBudgetState state = setBudgetViewModel.getState();
            setBudgetController.execute(state.getUsername(), state.getDailyLimit(),
                    state.getBalance(), state.getCategories());
        });
        back.addActionListener(evt -> {
            if (showLoggedIn != null) {
                showLoggedIn.run();
            }
        });

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.add(title);
        this.add(dateLabel);
        this.add(limitInfo);
        this.add(balanceInfo);
        this.add(balanceHint);
        this.add(new JLabel("Divide your budget into categories (optional)"));
        this.add(categoryInput);
        this.add(categoryScroll);
        this.add(removeCategory);
        this.add(messageLabel);
        this.add(buttons);

        for (Component component : getComponents()) {
            if (component instanceof javax.swing.JComponent) {
                ((javax.swing.JComponent) component)
                        .setAlignmentX(Component.CENTER_ALIGNMENT);
            }
        }

        refreshDate();

        KeyShortcuts.bindEscape(this, back);
        KeyShortcuts.bindEnter(this, save);
    }

    private static void onTextChange(JTextField field, Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                action.run();
            }
        });
    }

    private void refreshDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
                "EEEE, MMMM d, yyyy", Locale.ENGLISH);

        dateLabel.setText(
                LocalDate.now(ZoneOffset.UTC).format(formatter) + " (UTC)");
    }

    @Override
    public void stateChanged() {
        final SetBudgetState state = setBudgetViewModel.getState();
        refreshDate();
        refreshCategoryList();
        categoryNameField.setText("");
        categoryAmountField.setText("");

        if (!dailyLimitField.getText().equals(state.getDailyLimit())) {
            dailyLimitField.setText(state.getDailyLimit());
        }
        if (!balanceField.getText().equals(state.getBalance())) {
            balanceField.setText(state.getBalance());
        }

        if (!state.getErrorMessage().isEmpty()) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText(state.getErrorMessage());
        }
        else if (!state.getSuccessMessage().isEmpty()) {
            messageLabel.setForeground(new Color(0, 128, 0));
            messageLabel.setText(state.getSuccessMessage());
        }
        else {
            messageLabel.setText(" ");
        }

        balanceField.setEnabled(!state.isBalanceInitialized());

        balanceField.setToolTipText(
                state.isBalanceInitialized()
                        ? "Starting balance is already set. Record income or expenses to change your balance."
                        : "Enter your starting balance.");

        balanceHint.setText(
                state.isBalanceInitialized()
                        ? "Balance already set. Use transactions to change it."
                        : "Enter your starting balance.");
    }

    public void setSetBudgetController(SetBudgetController setBudgetController) {
        this.setBudgetController = setBudgetController;
    }

    public void setShowLoggedIn(Runnable showLoggedIn) {
        this.showLoggedIn = showLoggedIn;
    }

        private void addPendingCategory() {
        final String name = categoryNameField.getText().strip();
        final String amount = categoryAmountField.getText().strip();
        if (name.isEmpty() && amount.isEmpty()) {
            return;
        }
        final SetBudgetState state = setBudgetViewModel.getState();
        final List<SetBudgetCategoryRow> rows = new ArrayList<>(state.getCategories());
        rows.add(new SetBudgetCategoryRow(name, amount));
        state.setCategories(rows);
        categoryNameField.setText("");
        categoryAmountField.setText("");
        refreshCategoryList();
    }

    private void removeSelectedCategory() {
        final int index = categoryList.getSelectedIndex();
        if (index < 0) {
            return;
        }
        final SetBudgetState state = setBudgetViewModel.getState();
        final List<SetBudgetCategoryRow> rows = new ArrayList<>(state.getCategories());
        rows.remove(index);
        state.setCategories(rows);
        refreshCategoryList();
    }

    private void refreshCategoryList() {
        categoryListModel.clear();
        for (SetBudgetCategoryRow row : setBudgetViewModel.getState().getCategories()) {
            categoryListModel.addElement(row.getName() + " - " + row.getAmount());
        }
    }
}