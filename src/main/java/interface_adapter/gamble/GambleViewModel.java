package interface_adapter.gamble;

import java.util.ArrayList;
import java.util.List;

/** All state changes/listener notifications occur on the UI thread in the app. */
public final class GambleViewModel {
  public static final String VIEW_NAME = "gamble with coins";
  private final List<Runnable> listeners = new ArrayList<>();
  private GambleState state = new GambleState(null, "", false, null);

  public GambleState getState() {
    return state;
  }

  /** Replaces the view state and notifies registered listeners. */
  public void setState(GambleState state) {
    this.state = state;
    for (Runnable listener : listeners) {
      listener.run();
    }
  }

  public void addListener(Runnable listener) {
    listeners.add(listener);
  }
}
