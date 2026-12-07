package use_case.gamble;

import entity.GambleGame;
import java.io.IOException;

public interface GambleOutcomeGateway {
    GambleDraw draw(GambleGame game) throws IOException;
}
