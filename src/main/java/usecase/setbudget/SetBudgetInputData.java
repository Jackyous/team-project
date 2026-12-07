package usecase.setbudget;

/** The input data for the Set Budget Use Case. */
public class SetBudgetInputData {

  private final String username;
  private final String dailyLimitText;
  private final String balanceText;

  /** Creates a set budget input data value from the supplied fields. */
  public SetBudgetInputData(String username, String dailyLimitText, String balanceText) {
    this.username = username;
    this.dailyLimitText = dailyLimitText;
    this.balanceText = balanceText;
  }

  String getUsername() {
    return username;
  }

  String getDailyLimitText() {
    return dailyLimitText;
  }

  String getBalanceText() {
    return balanceText;
  }
}
