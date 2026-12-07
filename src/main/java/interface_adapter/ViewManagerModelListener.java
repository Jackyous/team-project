package interface_adapter;

/** Receives notifications when the active application view changes. */
public interface ViewManagerModelListener {

  /** Update which view is currently being displayed. */
  void viewChanged();
}
