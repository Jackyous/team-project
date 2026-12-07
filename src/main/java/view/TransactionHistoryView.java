package view;

import interface_adapter.transaction_history.TransactionHistoryState;
import interface_adapter.transaction_history.TransactionHistoryViewModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableCellRenderer;
import view.settings.ThemeManager;

/** Read-only, wrapping history table. User descriptions are never interpreted as HTML. */
public final class TransactionHistoryView extends JPanel {
  private final TransactionHistoryViewModel viewModel;
  private final JLabel dateRange = new JLabel();
  private final JLabel message = new JLabel("", SwingConstants.CENTER);
  private final HistoryTableModel tableModel = new HistoryTableModel();
  private final HistoryTable table = new HistoryTable(tableModel);
  private final JScrollPane scrollPane = new JScrollPane(table);
  private final CardLayout contentLayout = new CardLayout();
  private final JPanel content = new JPanel(contentLayout);
  private final JButton back = new JButton("Back");
  private Runnable backAction;

  /** Builds the screen and connects its view-model notifications. */
  public TransactionHistoryView(TransactionHistoryViewModel viewModel) {
    this.viewModel = viewModel;
    setLayout(new BorderLayout(10, 10));
    setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    JPanel heading = new JPanel();
    heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
    heading.add(new JLabel("History"));
    heading.add(Box.createVerticalStrut(5));
    heading.add(dateRange);
    add(heading, BorderLayout.NORTH);

    message.putClientProperty("html.disable", Boolean.TRUE);
    content.add(scrollPane, "records");
    content.add(message, "message");
    add(content, BorderLayout.CENTER);
    JPanel buttons = new JPanel();
    buttons.add(back);
    add(buttons, BorderLayout.SOUTH);
    back.setEnabled(false);
    back.addActionListener(event -> backAction.run());
    viewModel.addListener(this::stateChanged);
    stateChanged();

    KeyShortcuts.bindEscape(this, back);
  }

  public void setBackAction(Runnable action) {
    backAction = action;
    back.setEnabled(action != null);
  }

  private void stateChanged() {
    TransactionHistoryState state = viewModel.getState();
    dateRange.setText(state.getDateRange());
    tableModel.setRows(state.getRows());
    table.updateRowHeights();
    message.setText(state.getMessage());
    ThemeManager.setMessageColor(message, state.isError() ? "App.error" : "Label.foreground");
    contentLayout.show(content, state.getRows().isEmpty() ? "message" : "records");
    table.clearSelection();
    scrollPane.getVerticalScrollBar().setValue(0);
    revalidate();
    repaint();
  }

  private static final class HistoryTableModel extends AbstractTableModel {
    private final String[] headings = {"Description", "Type", "Amount"};
    private List<TransactionHistoryState.Row> rows = List.of();

    void setRows(List<TransactionHistoryState.Row> rows) {
      this.rows = List.copyOf(rows);
      fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
      return rows.size();
    }

    @Override
    public int getColumnCount() {
      return headings.length;
    }

    @Override
    public String getColumnName(int column) {
      return headings[column];
    }

    @Override
    public Class<?> getColumnClass(int column) {
      return String.class;
    }

    @Override
    public boolean isCellEditable(int row, int column) {
      return false;
    }

    @Override
    public Object getValueAt(int row, int column) {
      TransactionHistoryState.Row value = rows.get(row);
      switch (column) {
        case 0:
          return value.getDescription();
        case 1:
          return value.getType();
        case 2:
          return value.getAmount();
        default:
          throw new IndexOutOfBoundsException("Unknown history column");
      }
    }

    boolean isExpense(int row) {
      return rows.get(row).isExpense();
    }
  }

  private static final class HistoryTable extends JTable {
    private final DescriptionRenderer descriptionRenderer = new DescriptionRenderer();

    HistoryTable(HistoryTableModel model) {
      super(model);
      setFillsViewportHeight(true);
      setPreferredScrollableViewportSize(new Dimension(640, 320));
      setRowSelectionAllowed(false);
      setColumnSelectionAllowed(false);
      getTableHeader().setReorderingAllowed(false);
      getAccessibleContext().setAccessibleName("Transaction history");
      getColumnModel().getColumn(0).setPreferredWidth(400);
      getColumnModel().getColumn(0).setMinWidth(100);
      getColumnModel().getColumn(1).setPreferredWidth(110);
      getColumnModel().getColumn(1).setMinWidth(90);
      getColumnModel().getColumn(2).setPreferredWidth(130);
      getColumnModel().getColumn(2).setMinWidth(100);
    }

    @Override
    public TableCellRenderer getCellRenderer(int row, int column) {
      return column == 0 ? descriptionRenderer : super.getCellRenderer(row, column);
    }

    @Override
    public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
      Component component = super.prepareRenderer(renderer, row, column);
      boolean expense = ((HistoryTableModel) getModel()).isExpense(row);
      Color expenseColor = UIManager.getColor("App.error");
      if (expenseColor == null) {
        expenseColor = new Color(ThemeManager.isDarkMode() ? 0xFF9B9B : 0xB3261E);
      }
      component.setForeground(
          expense ? expenseColor : (ThemeManager.isDarkMode() ? Color.WHITE : Color.BLACK));
      component.setBackground(getBackground());
      return component;
    }

    @Override
    public void doLayout() {
      super.doLayout();
      updateRowHeights();
    }

    void updateRowHeights() {
      if (descriptionRenderer == null || getColumnCount() == 0) {
        return;
      }
      int width = Math.max(1, getColumnModel().getColumn(0).getWidth());
      int minimum = getFontMetrics(getFont()).getHeight() + 10;
      for (int row = 0; row < getRowCount(); row++) {
        Component renderer =
            descriptionRenderer.getTableCellRendererComponent(
                this, getValueAt(row, 0), false, false, row, 0);
        renderer.setSize(width, Integer.MAX_VALUE);
        int height = Math.max(minimum, renderer.getPreferredSize().height + getRowMargin());
        if (getRowHeight(row) != height) {
          setRowHeight(row, height);
        }
      }
    }
  }

  private static final class DescriptionRenderer extends JTextArea implements TableCellRenderer {
    DescriptionRenderer() {
      setLineWrap(true);
      setWrapStyleWord(true);
      setEditable(false);
      setOpaque(true);
      setMargin(new Insets(4, 6, 4, 6));
    }

    @Override
    public Component getTableCellRendererComponent(
        JTable table, Object value, boolean selected, boolean focused, int row, int column) {
      setFont(table.getFont());
      setText((String) value);
      return this;
    }
  }
}
