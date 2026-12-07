package usecase.viewbudgetprogress;

/** Defines how view budget progress results are delivered to the presentation layer. */
public interface ViewBudgetProgressOutputBoundary {
  void prepareSuccessView(ViewBudgetProgressOutputData data);

  void prepareFailView(String error);
}
