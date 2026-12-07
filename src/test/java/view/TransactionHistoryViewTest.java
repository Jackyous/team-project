package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static view.SwingTestComponents.button;
import static view.SwingTestComponents.find;

import interface_adapter.transaction_history.TransactionHistoryState;
import interface_adapter.transaction_history.TransactionHistoryViewModel;
import interface_adapter.view_budget_progress.ViewBudgetProgressViewModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import org.junit.jupiter.api.Test;
import view.settings.ThemeManager;

class TransactionHistoryViewTest {
  @Test
  void tableIsReadOnlyLiteralAndUpdatesColorsWhenThemeChanges() throws Exception {
    SwingUtilities.invokeAndWait(
        () -> {
          boolean previousTheme = ThemeManager.isDarkMode();
          try {
            ThemeManager.setDarkMode(false);
            TransactionHistoryViewModel model = new TransactionHistoryViewModel();
            TransactionHistoryView view = new TransactionHistoryView(model);
            model.setState(
                new TransactionHistoryState(
                    "2026-09-30 to 2026-11-29 (UTC)",
                    List.of(
                        new TransactionHistoryState.Row(
                            "<html><b>급여</b>\nline two\nline three", "INCOME", "$1234.50"),
                        new TransactionHistoryState.Row("점심 😀", "EXPENSE", "$12.50")),
                    "",
                    false));
            model.notifyStateChanged();
            JTable table = find(view, JTable.class);
            assertEquals(3, table.getColumnCount());
            assertEquals("Description", table.getColumnName(0));
            assertEquals("Type", table.getColumnName(1));
            assertEquals("Amount", table.getColumnName(2));
            assertFalse(table.isCellEditable(0, 0));
            table.setSize(640, 320);
            table.doLayout();
            Component renderer = table.prepareRenderer(table.getCellRenderer(0, 0), 0, 0);
            assertInstanceOf(JTextArea.class, renderer);
            assertEquals("<html><b>급여</b>\nline two\nline three", ((JTextArea) renderer).getText());
            assertTrue(
                table.getRowHeight(0) >= 3 * table.getFontMetrics(table.getFont()).getHeight());
            assertRowColor(table, 0, Color.BLACK);
            assertRowColor(table, 1, UIManager.getColor("App.error"));
            ThemeManager.setDarkMode(true);
            SwingUtilities.updateComponentTreeUI(view);
            table.doLayout();
            assertRowColor(table, 0, Color.WHITE);
            assertRowColor(table, 1, UIManager.getColor("App.error"));
            assertEquals(new Color(0xFF9B9B).getRGB(), UIManager.getColor("App.error").getRGB());
            ThemeManager.setDarkMode(false);
            SwingUtilities.updateComponentTreeUI(view);
            assertRowColor(table, 0, Color.BLACK);
            assertRowColor(table, 1, UIManager.getColor("App.error"));
          } finally {
            ThemeManager.setDarkMode(previousTheme);
          }
        });
  }

  @Test
  void emptyOrFailedHistoryClearsTableAndBackWorks() throws Exception {
    SwingUtilities.invokeAndWait(
        () -> {
          TransactionHistoryViewModel model = new TransactionHistoryViewModel();
          TransactionHistoryView view = new TransactionHistoryView(model);
          boolean[] returned = {false};
          view.setBackAction(() -> returned[0] = true);
          model.setState(
              new TransactionHistoryState(
                  "range",
                  List.of(new TransactionHistoryState.Row("Alice", "EXPENSE", "$1.00")),
                  "",
                  false));
          model.notifyStateChanged();
          assertEquals(1, find(view, JTable.class).getRowCount());
          model.setState(
              new TransactionHistoryState(
                  "range", List.of(), "No transactions recorded yet", false));
          model.notifyStateChanged();
          assertEquals(0, find(view, JTable.class).getRowCount());
          model.setState(new TransactionHistoryState("", List.of(), "Unable to load", true));
          model.notifyStateChanged();
          assertEquals(0, find(view, JTable.class).getRowCount());
          button(view, "Back").doClick();
          assertTrue(returned[0]);
        });
  }

  @Test
  void historyButtonIsBetweenRefreshAndBackAndWorksWithoutBudget() throws Exception {
    SwingUtilities.invokeAndWait(
        () -> {
          ViewBudgetProgressViewModel model = new ViewBudgetProgressViewModel();
          ViewBudgetProgressView view = new ViewBudgetProgressView(model);
          JButton history = button(view, "History");
          assertNotNull(history);
          assertFalse(history.isEnabled());
          Container buttons = history.getParent();
          assertEquals("Refresh", ((JButton) buttons.getComponent(0)).getText());
          assertEquals("History", ((JButton) buttons.getComponent(1)).getText());
          assertEquals("Back", ((JButton) buttons.getComponent(2)).getText());
          boolean[] opened = {false};
          view.setHistoryAction(() -> opened[0] = true);
          new interface_adapter.view_budget_progress.ViewBudgetProgressPresenter(model)
              .prepareFailView("Set a daily budget first.");
          assertTrue(history.isEnabled());
          history.doClick();
          assertTrue(opened[0]);
        });
  }

  private static void assertRowColor(JTable table, int row, Color expected) {
    for (int column = 0; column < table.getColumnCount(); column++) {
      assertEquals(
          expected,
          table.prepareRenderer(table.getCellRenderer(row, column), row, column).getForeground());
    }
  }
}
