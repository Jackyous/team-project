package entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class FrisbeeGameTest {
    private static final double EPSILON = 1e-8;

    @Test void beginsPausedAndFreezesMovementAndTimeWhilePaused() {
        FrisbeeGame game = new FrisbeeGame(0, 0, 2000, 0);
        assertTrue(game.isPaused());
        game.moveFrisbee(1, 1);
        game.update(1);
        assertEquals(2000, game.getFrisbeeX());
        assertEquals(0, game.getSurvivalSeconds());
        game.resume();
        game.moveFrisbee(3000, 0);
        game.update(1);
        assertEquals(450, game.getPetX(), EPSILON);
        assertEquals(1, game.getSurvivalSeconds(), EPSILON);
        game.pause();
        game.update(10);
        assertEquals(450, game.getPetX(), EPSILON);
        assertEquals(1, game.getSurvivalSeconds(), EPSILON);
        game.resume();
        game.update(1);
        assertEquals(900, game.getPetX(), EPSILON);
    }

    @Test void pursuitFollowsDirectionAndStopsAtContactInsteadOfOvershooting() {
        FrisbeeGame game = new FrisbeeGame(0, 0, 600, 800);
        game.resume();
        game.update(10);
        assertTrue(game.isGameOver());
        assertEquals(528, game.getPetX(), EPSILON);
        assertEquals(704, game.getPetY(), EPSILON);
        assertEquals(880.0 / 450, game.getSurvivalSeconds(), EPSILON);
        assertEquals(0, game.getHappinessReward());
        game.moveFrisbee(5000, 5000);
        game.update(100);
        game.resume();
        assertEquals(600, game.getFrisbeeX());
        assertEquals(800, game.getFrisbeeY());
        assertEquals(880.0 / 450, game.getSurvivalSeconds(), EPSILON);
    }

    @Test void touchingOnStartOrOnMouseMovementEndsTheRound() {
        FrisbeeGame game = new FrisbeeGame(0, 0, 120, 0);
        game.resume();
        game.update(0);
        assertTrue(game.isGameOver());
        assertEquals(0, game.getSurvivalSeconds());
        FrisbeeGame moved = new FrisbeeGame(0, 0, 1000, 0);
        moved.resume();
        moved.moveFrisbee(0, 120);
        assertTrue(moved.isGameOver());
    }

    @Test void largeUpdateMatchesSmallUpdatesAcrossSpeedChanges() {
        FrisbeeGame large = new FrisbeeGame(0, 0, 1000000, 0);
        FrisbeeGame small = new FrisbeeGame(0, 0, 1000000, 0);
        large.resume();
        small.resume();
        large.update(31);
        for (int i = 0; i < 62; i++) small.update(0.5);
        assertEquals(450 * 15 + 480 * 15 + 510, large.getPetX(), EPSILON);
        assertEquals(small.getPetX(), large.getPetX(), EPSILON);
        assertEquals(31, large.getSurvivalSeconds(), EPSILON);
        assertEquals(510, large.getSpeed(), EPSILON);
    }

    @ParameterizedTest @ValueSource(doubles = {29.999, 30, 59.999, 60, 300, 330})
    void rewardsWholeThirtySecondIntervalsOnlyAfterFinishAndCapsAtTen(double duration) {
        FrisbeeGame game = new FrisbeeGame(0, 0, 1000000, 0);
        game.resume();
        game.update(duration);
        assertFalse(game.isGameOver());
        assertEquals(0, game.getHappinessReward());
        game.moveFrisbee(game.getPetX(), game.getPetY());
        assertTrue(game.isGameOver());
        assertEquals(Math.min(10, (int) (duration / 30)), game.getHappinessReward());
    }

    @Test void invalidElapsedTimeCannotAdvanceTheRound() {
        FrisbeeGame game = new FrisbeeGame(0, 0, 1000, 0);
        game.resume();
        for (double invalid : new double[]{-1, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> game.update(invalid));
        }
        assertEquals(0, game.getSurvivalSeconds());
        assertEquals(0, game.getPetX());
        assertFalse(game.isGameOver());
    }
}
