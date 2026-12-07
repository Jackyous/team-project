package use_case.gamble;

import entity.GambleResult;
import java.io.IOException;

/** Defines the data operations required for gamble coin. */
public interface GambleCoinDataAccessInterface {
  String getCurrentUsername();

  int getCoinBalance(String username);

  /** Commit the entire round atomically, rejecting a changed session or balance. */
  void saveRound(String username, GambleResult result) throws IOException;
}
