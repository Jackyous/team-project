package interface_adapter.view_budget_progress;

import java.math.BigDecimal;
import java.math.RoundingMode;
import use_case.view_budget_progress.CategorySpending;
import use_case.view_budget_progress.ViewBudgetProgressOutputBoundary;
import use_case.view_budget_progress.ViewBudgetProgressOutputData;

/** Converts view budget progress results into state for the view. */
public class ViewBudgetProgressPresenter implements ViewBudgetProgressOutputBoundary {
  private final ViewBudgetProgressViewModel viewModel;

  public ViewBudgetProgressPresenter(ViewBudgetProgressViewModel viewModel) {
    this.viewModel = viewModel;
  }

  private String money(BigDecimal amount) {
    return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
  }

  @Override
  public void prepareSuccessView(ViewBudgetProgressOutputData data) {
    boolean over = data.getRemaining().signum() < 0;
    String message =
        "Date (UTC): "
            + data.getDate()
            + "\nDaily budget: "
            + money(data.getLimit())
            + "\nSpent today: "
            + money(data.getSpent())
            + (over ? "\nOver budget: " : "\nRemaining: ")
            + money(data.getRemaining().abs())
            + "\nBudget used: "
            + data.getPercentage().toPlainString()
            + "%";

    if (!data.getCategories().isEmpty()) {
      message += "\nSpending by category:";
      for (CategorySpending category : data.getCategories()) {
        BigDecimal left = category.getAllocation().subtract(category.getSpent());
        message +=
            "\n  "
                + category.getName()
                + ": "
                + money(category.getSpent())
                + " of "
                + money(category.getAllocation())
                + (left.signum() < 0
                    ? " (" + money(left.abs()) + " over)"
                    : " (" + money(left) + " left)");
      }
      if (data.getUncategorizedSpent().signum() > 0) {
        message += "\n  Uncategorized: " + money(data.getUncategorizedSpent());
      }
    }

    BigDecimal tomorrowLimit = data.getTomorrowLimit();
    if (tomorrowLimit != null && tomorrowLimit.compareTo(data.getLimit()) != 0) {
      message += "\nBudget from " + data.getDate().plusDays(1) + " (UTC): " + money(tomorrowLimit);
    }
    message += "\nBudget days start at 00:00 UTC.";
    int bar = data.getPercentage().min(new BigDecimal("100")).max(BigDecimal.ZERO).intValue();
    viewModel.setState(new ViewBudgetProgressState(message, bar, false));
    viewModel.notifyStateChanged();
  }

  @Override
  public void prepareFailView(String error) {
    viewModel.setState(new ViewBudgetProgressState(error, 0, true));
    viewModel.notifyStateChanged();
  }
}
