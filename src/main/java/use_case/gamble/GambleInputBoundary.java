package use_case.gamble;

/** Defines the operations available to request gamble. */
public interface GambleInputBoundary {
  void load();

  void execute(GambleInputData input);
}
