package interfaceadapter.viewbudgetprogress;

import usecase.viewbudgetprogress.ViewBudgetProgressInputBoundary;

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
