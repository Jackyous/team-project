package interface_adapter.view_budget_progress;

import use_case.view_budget_progress.ViewBudgetProgressInputBoundary;

/** Converts view requests into view budget progress use-case calls. */
public class ViewBudgetProgressController {
  private final ViewBudgetProgressInputBoundary interactor;

  public ViewBudgetProgressController(ViewBudgetProgressInputBoundary interactor) {
    this.interactor = interactor;
  }

  public void execute() {
    interactor.execute();
  }
}
