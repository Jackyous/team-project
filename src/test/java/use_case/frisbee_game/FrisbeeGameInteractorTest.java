package use_case.frisbee_game;

import entity.Pet;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FrisbeeGameInteractorTest {
    private final Store store = new Store();
    private final Output output = new Output();
    private final FrisbeeGameInteractor interactor = new FrisbeeGameInteractor(store, output);

    @Test void commandsBeforeStartAreHarmlessAndDoNotAccessStorage() {
        interactor.update(1);
        interactor.moveFrisbee(10, 10);
        interactor.pause();
        interactor.resume();
        interactor.exit();
        assertEquals(0, output.frames);
        assertTrue(output.rewards.isEmpty());
        assertEquals(0, store.reads);
        assertEquals(0, store.saves);
    }

    @Test void startsPausedAndPublishesMovementPauseAndResume() {
        start("alice");
        assertTrue(output.game.isPaused());
        assertFalse(output.game.isGameOver());
        assertEquals(0, output.game.getSurvivalSeconds());
        assertEquals(0, output.game.getPetX());
        assertEquals(0, output.game.getPetY());
        assertEquals(1000000, output.game.getFrisbeeX());
        assertEquals(0, output.game.getFrisbeeY());
        interactor.resume();
        assertFalse(output.game.isPaused());
        interactor.moveFrisbee(2000000, 0);
        interactor.update(1);
        assertEquals(450, output.game.getPetX(), 1e-8);
        assertEquals(2000000, output.game.getFrisbeeX());
        assertEquals(1, output.game.getSurvivalSeconds(), 1e-8);
        interactor.pause();
        interactor.update(10);
        assertTrue(output.game.isPaused());
        assertEquals(1, output.game.getSurvivalSeconds(), 1e-8);
        interactor.resume();
        interactor.update(1);
        assertEquals(2, output.game.getSurvivalSeconds(), 1e-8);
        assertTrue(output.rewards.isEmpty());
        assertEquals(0, store.reads);
    }

    @Test void shortRoundExplainsMinimumAndDoesNotReadOrSavePet() {
        start("alice");
        finishAfter(29);
        assertTrue(output.game.isGameOver());
        assertEquals(List.of("Round finished! Survive at least 30 seconds to earn happiness."), output.rewards);
        interactor.update(100);
        interactor.resume();
        assertEquals(1, output.rewards.size());
        assertEquals(0, store.reads);
        assertEquals(0, store.saves);
    }

    @Test void earnedRewardIsSavedOnceForTheOwnerBeforeSuccessIsShown() {
        store.pets.put("alice", pet("alice", 5));
        store.pets.put("bob", pet("bob", 2));
        output.onReward = () -> assertEquals(1, store.saves, "Confirm only after saving.");
        start("alice");
        finishAfter(60);
        assertEquals(7, store.pets.get("alice").getHappiness());
        assertEquals(2, store.pets.get("bob").getHappiness());
        assertEquals(5, store.pets.get("alice").getHunger());
        assertEquals(8, store.pets.get("alice").getHealth());
        assertEquals(List.of("Happiness +2\nCurrent happiness: 7/10"), output.rewards);
        interactor.update(100);
        interactor.moveFrisbee(0, 0);
        interactor.resume();
        interactor.pause();
        assertEquals(1, store.reads);
        assertEquals(1, store.saves);
        assertEquals(1, output.rewards.size());
    }

    @Test void rewardMessageReportsActualGainWhenHappinessReachesTen() {
        store.pets.put("alice", pet("alice", 9));
        start("alice");
        finishAfter(60);
        assertEquals(10, store.pets.get("alice").getHappiness());
        assertEquals(List.of("Happiness +1\nCurrent happiness: 10/10"), output.rewards);
    }

    @Test void alreadyHappyPetReportsZeroGain() {
        store.pets.put("alice", pet("alice", 10));
        start("alice");
        finishAfter(30);
        assertEquals(10, store.pets.get("alice").getHappiness());
        assertEquals(List.of("Happiness +0\nCurrent happiness: 10/10"), output.rewards);
    }

    @Test void missingPetDoesNotClaimRewardWasSaved() {
        start("alice");
        finishAfter(30);
        assertEquals(List.of("Could not award happiness: your pet was not found."), output.rewards);
        assertEquals(1, store.reads);
        assertEquals(0, store.saves);
        interactor.update(1);
        assertEquals(1, output.rewards.size());
    }

    @Test void lookupFailureIsReportedWithoutSavingOrAutomaticallyRetryingReward() {
        store.readFailure = new IllegalStateException("Pet data unavailable");
        start("alice");
        finishAfter(30);
        assertSaveFailureMessage();
        interactor.update(1);
        assertEquals(1, store.reads);
        assertEquals(0, store.saves);
        assertEquals(1, output.rewards.size());
    }

    @Test void saveFailureDoesNotConfirmRewardOrChangePersistedPet() {
        store.pets.put("alice", pet("alice", 5));
        store.saveFailure = new UncheckedIOException(new IOException("Disk unavailable"));
        start("alice");
        finishAfter(30);
        assertSaveFailureMessage();
        assertEquals(5, store.pets.get("alice").getHappiness());
        interactor.update(1);
        assertEquals(1, store.saveAttempts);
        assertEquals(0, store.saves);
        assertEquals(1, output.rewards.size());
    }

    @Test void leavingUnfinishedRoundDiscardsItWithoutReward() {
        store.pets.put("alice", pet("alice", 5));
        start("alice");
        interactor.resume();
        interactor.update(60);
        int frames = output.frames;
        interactor.exit();
        interactor.update(10);
        interactor.moveFrisbee(0, 0);
        interactor.resume();
        assertEquals(frames, output.frames);
        assertTrue(output.rewards.isEmpty());
        assertEquals(0, store.reads);
        assertEquals(5, store.pets.get("alice").getHappiness());
    }

    @Test void startingAnotherRoundResetsTimeAndAllowsItsOwnReward() {
        store.pets.put("alice", pet("alice", 5));
        store.pets.put("bob", pet("bob", 2));
        start("alice");
        finishAfter(30);
        interactor.exit();
        start("bob");
        assertTrue(output.game.isPaused());
        assertFalse(output.game.isGameOver());
        assertEquals(0, output.game.getSurvivalSeconds());
        finishAfter(30);
        assertEquals(6, store.pets.get("alice").getHappiness());
        assertEquals(3, store.pets.get("bob").getHappiness());
        assertEquals(2, store.saves);
        assertEquals(2, output.rewards.size());
    }

    @Test void collisionDuringUpdateAlsoCompletesRound() {
        interactor.start("alice", 0, 0, 570, 0);
        interactor.resume();
        interactor.update(2);
        assertTrue(output.game.isGameOver());
        assertEquals(1, output.game.getSurvivalSeconds(), 1e-8);
        assertEquals(1, output.rewards.size());
        assertEquals(0, store.reads);
    }

    private void start(String username) {
        interactor.start(username, 0, 0, 1000000, 0);
    }

    private void finishAfter(double seconds) {
        interactor.resume();
        interactor.update(seconds);
        assertFalse(output.game.isGameOver());
        interactor.moveFrisbee(output.game.getPetX(), output.game.getPetY());
    }

    private void assertSaveFailureMessage() {
        assertEquals(List.of("Could not save your pet's reward. The reward was not confirmed."), output.rewards);
    }

    private static Pet pet(String username, int happiness) {
        return new Pet(username, "Miso", Pet.Species.CAT, "cat.png", 5, happiness, 8,
                Instant.parse("2026-12-07T00:00:00Z"));
    }

    private static class Store implements FrisbeeGameDataAccessInterface {
        final Map<String, Pet> pets = new HashMap<>();
        int reads;
        int saves;
        int saveAttempts;
        RuntimeException readFailure;
        RuntimeException saveFailure;

        @Override public Pet findByOwnerUsername(String username) {
            reads++;
            if (readFailure != null) throw readFailure;
            Pet stored = pets.get(username);
            // Model the file DAO: a read returns a detached object, not the persisted state.
            return stored == null ? null : new Pet(stored.getOwnerUsername(), stored.getName(),
                    stored.getSpecies(), stored.getImageUrl(), stored.getHunger(),
                    stored.getHappiness(), stored.getHealth(), stored.getLastUpdated());
        }

        @Override public void save(Pet pet) {
            saveAttempts++;
            if (saveFailure != null) throw saveFailure;
            pets.put(pet.getOwnerUsername(), pet);
            saves++;
        }
    }

    private static class Output implements FrisbeeGameOutputBoundary {
        FrisbeeGameOutputData game;
        int frames;
        final List<String> rewards = new ArrayList<>();
        Runnable onReward = () -> { };

        @Override public void presentGame(FrisbeeGameOutputData data) {
            game = data;
            frames++;
        }

        @Override public void presentReward(String message) {
            onReward.run();
            rewards.add(message);
        }
    }
}
