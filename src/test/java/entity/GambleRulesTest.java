package entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class GambleRulesTest {
    @ParameterizedTest @EnumSource(GambleGame.class)
    void everyOutcomeHasCorrectPayoutAndExpectedNet(GambleGame game) {
        int first = game == GambleGame.CARD_EXACT ? 25 : 1;
        int second = game == GambleGame.DICE_TWO_FACES ? 4 : -1;
        GambleBet bet = new GambleBet(game, 7, first, second);
        int wins = 0;
        int totalNet = 0;
        for (int draw = 0; draw < game.getOutcomeCount(); draw++) {
            GambleResult result = bet.resolve(new GambleOutcome(game, draw), 100);
            totalNet += result.getAfter() - 100;
            if (result.getPayout() > 0) {
                wins++;
                assertEquals(7 * game.getMultiplier(), result.getPayout());
                assertEquals(93 + result.getPayout(), result.getAfter());
            } else {
                assertEquals(draw >= 52 ? 86 : 93, result.getAfter());
            }
        }
        int expectedWins = game == GambleGame.DICE_TWO_FACES ? 2 : game == GambleGame.CARD_RANK ? 4
                : game == GambleGame.CARD_SUIT ? 13 : 1;
        assertEquals(expectedWins, wins);
        assertEquals(game.isCardGame() ? -28 : 0, totalNet);
    }

    @Test void allCardGuessesMapToTheCorrectCardRankAndSuit() {
        for (int suit = 0; suit < 4; suit++) {
            for (int rank = 0; rank < 13; rank++) {
                int card = suit * 13 + rank;
                for (GambleGame game : new GambleGame[]{GambleGame.CARD_EXACT, GambleGame.CARD_RANK,
                        GambleGame.CARD_SUIT}) {
                    int guess = game == GambleGame.CARD_EXACT ? card : game == GambleGame.CARD_RANK ? rank : suit;
                    GambleBet bet = new GambleBet(game, 1, guess, -1);
                    assertEquals(game.getMultiplier(), bet.resolve(new GambleOutcome(game, card), 100).getPayout());
                    assertEquals(0, bet.resolve(new GambleOutcome(game, 52), 100).getPayout());
                    assertEquals(0, bet.resolve(new GambleOutcome(game, 53), 100).getPayout());
                }
            }
        }
    }

    @ParameterizedTest @ValueSource(ints = {7, 8, 10, 13, 14, 15})
    void bothJokersDeductAnotherBetButStopAtZero(int balance) {
        for (GambleGame game : new GambleGame[]{GambleGame.CARD_EXACT, GambleGame.CARD_RANK, GambleGame.CARD_SUIT}) {
            for (int joker : new int[]{52, 53}) {
                GambleResult result = new GambleBet(game, 7, 0, -1).resolve(new GambleOutcome(game, joker), balance);
                assertEquals(Math.max(0, balance - 14), result.getAfter());
                assertEquals(Math.min(7, balance - 7), result.getPenalty());
                assertEquals(0, result.getPayout());
            }
        }
    }

    @Test void validatesBetGuessesAvailableCoinsAndOverflow() {
        for (int stake : new int[]{-1, 0, 8, Integer.MAX_VALUE}) {
            assertThrows(IllegalArgumentException.class, () -> new GambleBet(GambleGame.COIN_FLIP, stake, 0, -1));
        }
        assertThrows(IllegalArgumentException.class, () -> new GambleBet(null, 1, 0, -1));
        assertThrows(IllegalArgumentException.class, () -> new GambleBet(GambleGame.DICE_TWO_FACES, 1, 2, -1));
        assertThrows(IllegalArgumentException.class, () -> new GambleBet(GambleGame.DICE_TWO_FACES, 1, 0, 6));
        assertThrows(IllegalArgumentException.class, () -> new GambleBet(GambleGame.CARD_EXACT, 1, 52, -1));
        assertThrows(IllegalArgumentException.class, () -> new GambleBet(GambleGame.CARD_RANK, 1, 13, -1));
        assertThrows(IllegalArgumentException.class, () -> new GambleBet(GambleGame.CARD_SUIT, 1, 4, -1));
        GambleBet bet = new GambleBet(GambleGame.COIN_FLIP, 7, 0, -1);
        assertThrows(IllegalArgumentException.class, () -> bet.validateBalance(6));
        assertThrows(IllegalArgumentException.class, () -> bet.validateBalance(Integer.MAX_VALUE));
        assertThrows(IllegalArgumentException.class, () -> bet.resolve(new GambleOutcome(GambleGame.DICE_ONE_FACE, 0), 10));
    }

    @ParameterizedTest @ValueSource(ints = {0, 1, 2, 3, 4, 5})
    void repeatedDieFaceWinsOnOnlyThatFaceAndPaysOnce(int face) {
        for (int stake = 1; stake <= 7; stake++) {
            GambleBet bet = new GambleBet(GambleGame.DICE_TWO_FACES, stake, face, face);
            int wins = 0;
            int totalNet = 0;
            for (int roll = 0; roll < 6; roll++) {
                GambleResult result = bet.resolve(new GambleOutcome(GambleGame.DICE_TWO_FACES, roll), 100);
                int payout = roll == face ? 3 * stake : 0;
                assertEquals(payout, result.getPayout());
                assertEquals(100 - stake + payout, result.getAfter());
                if (payout > 0) { wins++; }
                totalNet += result.getAfter() - 100;
            }
            assertEquals(1, wins);
            assertEquals(-3 * stake, totalNet);
        }
    }

    @Test void cardCodesIncludeTenAndBothJokers() {
        String ranks = "A234567890JQK";
        String suits = "SHDC";
        for (int s = 0; s < 4; s++) {
            for (int r = 0; r < 13; r++) {
                assertEquals(s * 13 + r, GambleOutcome.fromCardCode(GambleGame.CARD_EXACT,
                        "" + ranks.charAt(r) + suits.charAt(s)).getIndex());
            }
        }
        assertEquals("10 of Hearts", GambleOutcome.fromCardCode(GambleGame.CARD_EXACT, "0H").getLabel());
        assertTrue(GambleOutcome.fromCardCode(GambleGame.CARD_SUIT, "X1").isJoker());
        assertTrue(GambleOutcome.fromCardCode(GambleGame.CARD_RANK, "X2").isJoker());
        for (String invalid : new String[]{"", "10H", "ZZ", "X3"}) {
            assertThrows(IllegalArgumentException.class, () -> GambleOutcome.fromCardCode(GambleGame.CARD_EXACT, invalid));
        }
    }
}
