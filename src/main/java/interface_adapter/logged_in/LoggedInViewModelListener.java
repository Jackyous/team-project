package interface_adapter.logged_in;

/** Receives notifications when the logged in view state changes. */
public interface LoggedInViewModelListener {

  /** The logged-in state was updated. */
  void stateChanged();

  /** A password change attempt occurred. */
  void passwordChanged();
}
