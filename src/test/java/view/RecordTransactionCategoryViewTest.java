package view;

import entity.Transaction;
import interface_adapter.record_transaction.RecordTransactionViewModel;
import interface_adapter.record_transaction.RecordTransactionController;
import interface_adapter.record_transaction.RecordTransactionPresenter;
import use_case.record_transaction.RecordTransactionDataAccessInterface;
import use_case.record_transaction.RecordTransactionInteractor;
import org.junit.jupiter.api.Test;

import javax.swing.JComboBox;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.JTextField;
import javax.swing.JTextArea;
import java.awt.Component;
import java.awt.Container;
import java.util.List;
import java.util.ArrayList;

import static view.SwingTestComponents.button;
import static view.SwingTestComponents.find;
import static org.junit.jupiter.api.Assertions.*;

class RecordTransactionCategoryViewTest {
    @SuppressWarnings("unchecked")
    private static JComboBox<String> findCategoryBox(Container parent) {
        for (Component child : parent.getComponents()) {
            if (child instanceof JComboBox) {
                JComboBox<?> candidate = (JComboBox<?>) child;
                if (candidate.getItemCount() > 0 && candidate.getItemAt(0) instanceof String) {
                    return (JComboBox<String>) candidate;
                }
            }
            if (child instanceof Container) {
                JComboBox<String> found = findCategoryBox((Container) child);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    @Test
    void savingSendsTheChosenCategoryAndIncomeDropsIt() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            List<Transaction> saved = new ArrayList<>();
            RecordTransactionDataAccessInterface store = new RecordTransactionDataAccessInterface() {
                @Override public String getCurrentUsername() { return "alice"; }
                @Override public void save(String id, Transaction t) { saved.add(t); }
                @Override public List<String> getCategoryNames(String id) { return List.of("Food", "Fun"); }
            };
            RecordTransactionViewModel model = new RecordTransactionViewModel();
            RecordTransactionView view = new RecordTransactionView(model);
            view.setRecordTransactionController(new RecordTransactionController(
                    new RecordTransactionInteractor(store, new RecordTransactionPresenter(model))));
            model.getState().setCategoryNames(List.of("Food", "Fun"));
            model.notifyStateChanged();

            JTextField amount = find(view, JTextField.class);
            JTextArea description = find(view, JTextArea.class);
            JComboBox<String> box = findCategoryBox(view);

            amount.setText("5");
            description.setText("Lunch");
            box.setSelectedItem("Food");
            button(view, "Save").doClick();
            assertEquals(1, saved.size());
            assertEquals("Food", saved.get(0).getCategory());

            amount.setText("7");
            description.setText("Snack");
            box.setSelectedItem("No category");
            button(view, "Save").doClick();
            assertEquals("", saved.get(1).getCategory());

            model.getState().setType(Transaction.Type.INCOME);
            model.getState().setCategory("Fun");
            model.notifyStateChanged();
            amount.setText("9");
            description.setText("Gift");
            button(view, "Save").doClick();
            assertEquals("", saved.get(2).getCategory());
        });
    }
}