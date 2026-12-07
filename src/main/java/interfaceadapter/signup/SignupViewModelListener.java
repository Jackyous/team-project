package interfaceadapter.signup;

/** Receives notifications when the signup view state changes. */
public interface SignupViewModelListener {

  /** The signup state was updated. */
  void stateChanged();
}
