package interface_adapter.transaction_history;

import java.util.ArrayList;
import java.util.List;

/** Holds transaction history view state and notifies listeners of updates. */
public final class TransactionHistoryViewModel {
  public static final String VIEW_NAME = "transaction history";
  private final List<Runnable> listeners = new ArrayList<>();
  private TransactionHistoryState state = new TransactionHistoryState("", List.of(), "", false);

  public TransactionHistoryState getState() {
    return state;
  }

  public void setState(TransactionHistoryState state) {
    this.state = state;
  }

  public void addListener(Runnable listener) {
    listeners.add(listener);
  }

  /** Notifies registered listeners that the view state has changed. */
  public void notifyStateChanged() {
    for (Runnable listener : listeners) {
      listener.run();
    }
  }
}
