package interface_adapter.frisbee_game;

import java.util.ArrayList;
import java.util.List;

/** Holds frisbee game view state and notifies listeners of updates. */
public class FrisbeeGameViewModel {

  private FrisbeeGameState state = new FrisbeeGameState(100, 100, 200, 200, true, false, 0);

  private final List<FrisbeeGameViewModelListener> listeners = new ArrayList<>();

  public FrisbeeGameState getState() {
    return state;
  }

  public void setState(FrisbeeGameState state) {
    this.state = state;
  }

  public void addListener(FrisbeeGameViewModelListener listener) {
    listeners.add(listener);
  }

  /** Notifies registered listeners that the view state has changed. */
  public void notifyStateChanged() {
    for (FrisbeeGameViewModelListener listener : listeners) {
      listener.stateChanged();
    }
  }
}
