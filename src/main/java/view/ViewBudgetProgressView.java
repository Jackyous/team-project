package view;

import interface_adapter.view_budget_progress.ViewBudgetProgressController;
import interface_adapter.view_budget_progress.ViewBudgetProgressState;
import interface_adapter.view_budget_progress.ViewBudgetProgressViewModel;
import java.awt.BorderLayout;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/** Displays the view budget progress screen and handles its user interactions. */
public class ViewBudgetProgressView extends JPanel {
  private final ViewBudgetProgressViewModel viewModel;
  private final JTextArea summary = new JTextArea(9, 40);
  private final JProgressBar progress = new JProgressBar(0, 100);
  private final JButton refresh = new JButton("Refresh");
  private final JButton history = new JButton("History");
  private Runnable historyAction;
  private final JButton back = new JButton("Back");
  private ViewBudgetProgressController controller;
  private Runnable backAction;

  /** Builds the screen and connects its view-model notifications. */
  public ViewBudgetProgressView(ViewBudgetProgressViewModel viewModel) {
    this.viewModel = viewModel;
    setLayout(new BorderLayout(10, 10));
    setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    summary.setEditable(false);
    summary.setLineWrap(true);
    summary.setWrapStyleWord(true);
    add(new JLabel("Daily Budget Progress (UTC)"), BorderLayout.NORTH);
    add(new JScrollPane(summary), BorderLayout.CENTER);
    JPanel footer = new JPanel(new BorderLayout());
    footer.add(progress, BorderLayout.NORTH);
    JPanel buttons = new JPanel();
    buttons.add(refresh);
    buttons.add(history);
    buttons.add(back);
    footer.add(buttons, BorderLayout.SOUTH);
    add(footer, BorderLayout.SOUTH);
    refresh.setEnabled(false);
    history.setEnabled(false);
    history.addActionListener(event -> historyAction.run());
    back.setEnabled(false);
    refresh.addActionListener(event -> controller.execute());
    back.addActionListener(event -> backAction.run());
    viewModel.addListener(this::stateChanged);
    stateChanged();

    KeyShortcuts.bindLetter(this, KeyEvent.VK_H, history);
    KeyShortcuts.bindLetter(this, KeyEvent.VK_R, refresh);
    KeyShortcuts.bindEscape(this, back);
  }

  public void setController(ViewBudgetProgressController controller) {
    this.controller = controller;
    refresh.setEnabled(controller != null);
  }

  public void setHistoryAction(Runnable action) {
    historyAction = action;
    history.setEnabled(action != null);
  }

  public void setBackAction(Runnable action) {
    backAction = action;
    back.setEnabled(action != null);
  }

  private void stateChanged() {
    ViewBudgetProgressState state = viewModel.getState();
    summary.setText(state.getMessage());
    summary.setCaretPosition(0);
    view.settings.ThemeManager.setMessageColor(
        summary, state.isError() ? "App.error" : "TextArea.foreground");
    progress.setValue(state.getPercentage());
    progress.setVisible(!state.isError());
  }
}
