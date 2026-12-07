package interfaceadapter.viewbudgetprogress;

import java.math.BigDecimal;
import java.math.RoundingMode;
import usecase.viewbudgetprogress.ViewBudgetProgressOutputBoundary;
import usecase.viewbudgetprogress.ViewBudgetProgressOutputData;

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
