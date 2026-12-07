package interface_adapter.interact_with_pet;

import java.util.ArrayList;
import java.util.List;

/** Holds interact with pet view state and notifies listeners of updates. */
public class InteractWithPetViewModel {

  public static final String VIEW_NAME = "interact with pet";

  private InteractWithPetState state = new InteractWithPetState();

  private final List<InteractWithPetViewModelListener> listeners = new ArrayList<>();

  public InteractWithPetState getState() {
    return state;
  }

  public void setState(InteractWithPetState state) {
    this.state = state;
  }

  public void addListener(InteractWithPetViewModelListener listener) {
    listeners.add(listener);
  }

  /** Notifies registered listeners that the view state has changed. */
  public void notifyStateChanged() {
    for (InteractWithPetViewModelListener listener : listeners) {
      listener.stateChanged();
    }
  }
}
