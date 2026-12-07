package view;

import interface_adapter.set_budget.SetBudgetCategoryRow;
import interface_adapter.set_budget.SetBudgetState;
import interface_adapter.set_budget.SetBudgetViewModel;
import org.junit.jupiter.api.Test;

import javax.swing.JList;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static view.SwingTestComponents.find;

class SetBudgetCategoryListViewTest {
    private static void collectFields(Container parent, List<JTextField> fields) {
        for (Component child : parent.getComponents()) {
            if (child instanceof JTextField) {
                fields.add((JTextField) child);
            }
            if (child instanceof Container) {
                collectFields((Container) child, fields);
            }
        }
    }

    @Test
    void listFollowsTheCurrentAccountAndPendingTextDoesNotCarryOver() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            SetBudgetViewModel model = new SetBudgetViewModel();
            SetBudgetView view = new SetBudgetView(model);
            JList<?> list = find(view, JList.class);
            List<JTextField> fields = new ArrayList<>();
            collectFields(view, fields);
            JTextField pendingName = fields.get(2);
            JTextField pendingAmount = fields.get(3);

            SetBudgetState alice = new SetBudgetState();
            alice.setUsername("alice");
            alice.setCategories(List.of(new SetBudgetCategoryRow("Food", "30")));
            model.setState(alice);
            model.notifyStateChanged();
            assertEquals(1, list.getModel().getSize());

            pendingName.setText("Leftover");
            pendingAmount.setText("5");

            SetBudgetState bob = new SetBudgetState();
            bob.setUsername("bob");
            model.setState(bob);
            model.notifyStateChanged();

            assertEquals(0, list.getModel().getSize());
            assertEquals("", pendingName.getText());
            assertEquals("", pendingAmount.getText());
        });
    }
}
