package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static view.SwingTestComponents.button;
import static view.SwingTestComponents.find;

import data_access.InMemoryTransactionDataAccessObject;
import data_access.InMemoryUserDataAccessObject;
import interface_adapter.record_transaction.RecordTransactionController;
import interface_adapter.record_transaction.RecordTransactionPresenter;
import interface_adapter.record_transaction.RecordTransactionState;
import interface_adapter.record_transaction.RecordTransactionViewModel;
import java.awt.Component;
import java.awt.Container;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import use_case.record_transaction.RecordTransactionInteractor;

class RecordTransactionDescriptionViewTest {
  @Test
  void counterValidationFormRetentionAndSuccessResetUseTheSameRules() throws Exception {
    SwingUtilities.invokeAndWait(
        () -> {
          InMemoryUserDataAccessObject users = new InMemoryUserDataAccessObject();
          users.setCurrentUsername("alice");
          InMemoryTransactionDataAccessObject store =
              new InMemoryTransactionDataAccessObject(users);
          RecordTransactionViewModel model = new RecordTransactionViewModel();
          RecordTransactionView view = new RecordTransactionView(model);
          view.setRecordTransactionController(
              new RecordTransactionController(
                  new RecordTransactionInteractor(store, new RecordTransactionPresenter(model))));
          JTextArea description = find(view, JTextArea.class);
          JTextField amount = find(view, JTextField.class);
          assertNotNull(description);
          amount.setText("12.50");
          description.setText("😀".repeat(201));
          assertEquals("201/200", counter(view).getText());
          button(view, "Save").doClick();
          assertTrue(store.getTransactions("alice").isEmpty());
          assertNotNull(model.getState().getError());
          assertEquals("😀".repeat(201), description.getText());
          assertEquals("12.50", amount.getText());
          description.setText("  " + "😀".repeat(200) + "\n");
          assertEquals("200/200", counter(view).getText());
          button(view, "Save").doClick();
          assertEquals("😀".repeat(200), store.getTransactions("alice").get(0).getDescription());
          assertEquals("", description.getText());
          assertEquals("", amount.getText());
          assertEquals("0/200", counter(view).getText());
          assertNull(model.getState().getError());
          description.setText("Line one\nLine two");
          assertEquals("17/200", counter(view).getText());
          model.setState(new RecordTransactionState());
          model.notifyStateChanged();
          assertEquals("", description.getText());
          assertEquals("0/200", counter(view).getText());
        });
  }

  private static JLabel counter(Container parent) {
    for (Component child : parent.getComponents()) {
      if (child instanceof JLabel && ((JLabel) child).getText().endsWith("/200")) {
        return (JLabel) child;
      }
      if (child instanceof Container) {
        JLabel result = counter((Container) child);
        if (result != null) {
          return result;
        }
      }
    }
    return null;
  }
}
