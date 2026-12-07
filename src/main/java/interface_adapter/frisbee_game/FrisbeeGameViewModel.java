package interface_adapter.frisbee_game;

import java.util.ArrayList;
import java.util.List;

public class FrisbeeGameViewModel {

    private FrisbeeGameState state = new FrisbeeGameState(
            100, 100, 200, 200, true, false, 0
    );

    private final List<FrisbeeGameViewModelListener> listeners =
            new ArrayList<>();

    public FrisbeeGameState getState() {
        return state;
    }

    public void setState(FrisbeeGameState state) {
        this.state = state;
    }

    public void addListener(FrisbeeGameViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (FrisbeeGameViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}