package interface_adapter.view_budget_progress;

/** Stores the values displayed by the view budget progress view. */
public class ViewBudgetProgressState {
  private final String message;
  private final int percentage;
  private final boolean error;

  /** Creates a view budget progress state value from the supplied fields. */
  public ViewBudgetProgressState(String message, int percentage, boolean error) {
    this.message = message;
    this.percentage = percentage;
    this.error = error;
  }

  public String getMessage() {
    return message;
  }

  public int getPercentage() {
    return percentage;
  }

  public boolean isError() {
    return error;
  }
}
