package interfaceadapter.login;

/** Receives notifications when the login view state changes. */
public interface LoginViewModelListener {

  /** The login state was updated. */
  void stateChanged();
}
