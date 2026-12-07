package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static view.SwingTestComponents.button;

import dataaccess.InMemorySetBudgetDataAccessObject;
import interfaceadapter.ViewManagerModel;
import interfaceadapter.loggedin.LoggedInViewModel;
import interfaceadapter.setbudget.SetBudgetController;
import interfaceadapter.setbudget.SetBudgetPresenter;
import interfaceadapter.setbudget.SetBudgetViewModel;
import java.awt.Component;
import java.awt.Container;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import usecase.setbudget.SetBudgetInteractor;

class SetBudgetMoneyValidationViewTest {
  @Test
  void saveReportsErrorsKeepsInputAndAcceptsZeroStartingBalance() throws Exception {
    SwingUtilities.invokeAndWait(
        () -> {
          InMemorySetBudgetDataAccessObject store = new InMemorySetBudgetDataAccessObject();
          SetBudgetViewModel model = new SetBudgetViewModel();
          model.getState().setUsername("alice");
          SetBudgetView view = new SetBudgetView(model);
          view.setSetBudgetController(
              new SetBudgetController(
                  new SetBudgetInteractor(
                      store,
                      new SetBudgetPresenter(
                          new ViewManagerModel(), model, new LoggedInViewModel()))));
          List<JTextField> fields = new ArrayList<>();
          collectFields(view, fields);
          assertEquals(2, fields.size());
          JTextField dailyBudget = fields.get(0);
          JTextField startingBalance = fields.get(1);

          dailyBudget.setText("100.001");
          startingBalance.setText("0");
          button(view, "Save").doClick();
          assertTrue(model.getState().getErrorMessage().startsWith("Daily budget"));
          assertEquals("100.001", dailyBudget.getText());
          assertEquals("0", startingBalance.getText());
          assertFalse(store.hasBudget("alice"));

          dailyBudget.setText("100");
          startingBalance.setText("-1");
          button(view, "Save").doClick();
          assertTrue(model.getState().getErrorMessage().startsWith("Starting balance"));
          assertEquals("-1", startingBalance.getText());
          assertNull(store.getWallet("alice"));
          assertFalse(store.hasBudget("alice"));

          startingBalance.setText("0");
          button(view, "Save").doClick();
          assertEquals("", model.getState().getErrorMessage());
          assertEquals("Budget saved.", model.getState().getSuccessMessage());
          assertEquals(BigDecimal.ZERO, store.getWallet("alice").getBalance());
          assertTrue(model.getState().isBalanceInitialized());
          assertFalse(startingBalance.isEnabled());

          dailyBudget.setText("1e3");
          button(view, "Save").doClick();
          assertTrue(model.getState().getErrorMessage().startsWith("Daily budget"));
          assertEquals("", model.getState().getSuccessMessage());
          assertEquals("1e3", dailyBudget.getText());
          assertEquals(BigDecimal.ZERO, store.getWallet("alice").getBalance());
        });
  }

  private static void collectFields(Container parent, List<JTextField> fields) {
    for (Component child : parent.getComponents()) {
      if (child instanceof JTextField) {
        fields.add((JTextField) child);
      } else if (child instanceof Container) {
        collectFields((Container) child, fields);
      }
    }
  }
}
