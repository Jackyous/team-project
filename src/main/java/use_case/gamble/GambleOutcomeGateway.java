package use_case.gamble;

import entity.GambleGame;
import java.io.IOException;

/** Supplies outcomes for the selected gambling game. */
public interface GambleOutcomeGateway {
  GambleDraw draw(GambleGame game) throws IOException;
}
