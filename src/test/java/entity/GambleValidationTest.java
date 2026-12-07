package entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import static org.junit.jupiter.api.Assertions.*;

class GambleValidationTest {
    @ParameterizedTest @EnumSource(GambleGame.class)
    void rejectsOutcomesOutsideEachGamesRange(GambleGame game) {
        assertThrows(IllegalArgumentException.class, () -> new GambleOutcome(game, -1));
        assertThrows(IllegalArgumentException.class, () -> new GambleOutcome(game, game.getOutcomeCount()));
        assertThrows(IllegalArgumentException.class,
                () -> new GambleBet(game, 1, -1, game == GambleGame.DICE_TWO_FACES ? 0 : -1));
    }

    @Test void rejectsMissingOutcomeAndExtraGuessForOneGuessGame() {
        GambleBet bet = new GambleBet(GambleGame.COIN_FLIP, 1, 0, -1);
        assertThrows(IllegalArgumentException.class, () -> bet.resolve(null, 20));
        assertThrows(IllegalArgumentException.class, () -> new GambleBet(GambleGame.COIN_FLIP, 1, 0, 1));
        assertThrows(NullPointerException.class, () -> new GambleOutcome(null, 0));
    }

    @Test void rejectsMalformedCardResponsesAndNonCardGame() {
        for (String code : new String[]{null, "", "A", "ASH", "1S", "AZ"}) {
            assertThrows(IllegalArgumentException.class,
                    () -> GambleOutcome.fromCardCode(GambleGame.CARD_EXACT, code));
        }
        assertThrows(IllegalArgumentException.class, () -> GambleOutcome.fromCardCode(null, "AS"));
        assertThrows(IllegalArgumentException.class, () -> GambleOutcome.fromCardCode(GambleGame.COIN_FLIP, "AS"));
    }
}
