package interface_adapter.login;

/** Receives notifications when the login view state changes. */
public interface LoginViewModelListener {

  /** The login state was updated. */
  void stateChanged();
}
