package interface_adapter.gamble;

import use_case.gamble.GambleOutputData;

/** Stores the values displayed by the gamble view. */
public final class GambleState {
  private final Integer coins;
  private final String message;
  private final boolean error;
  private final GambleOutputData result;

  /** Creates a gamble state value from the supplied fields. */
  public GambleState(Integer coins, String message, boolean error, GambleOutputData result) {
    this.coins = coins;
    this.message = message;
    this.error = error;
    this.result = result;
  }

  public Integer getCoins() {
    return coins;
  }

  public String getMessage() {
    return message;
  }

  public boolean isError() {
    return error;
  }

  public GambleOutputData getResult() {
    return result;
  }
}
