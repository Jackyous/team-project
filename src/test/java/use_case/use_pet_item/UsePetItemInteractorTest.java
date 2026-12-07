package use_case.use_pet_item;

import entity.Item;
import entity.Pet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class UsePetItemInteractorTest {
    private FakeData data;
    private Output output;
    private UsePetItemInteractor interactor;

    @BeforeEach void setUp() {
        data = new FakeData();
        data.stored = pet(6, 7);
        data.item = new Item("food", "Food", Item.Type.FOOD, 10, 3);
        data.quantity = 2;
        output = new Output();
        interactor = new UsePetItemInteractor(data, output);
    }

    @Test void foodReducesHungerAndConsumesExactlyOneOwnedItem() {
        use("alice", "food");
        assertEquals(1, data.commits);
        assertEquals(3, data.stored.getHunger());
        assertEquals(1, data.quantity);
        assertEquals("food", output.success.getItemId());
        assertEquals(1, output.success.getQuantityRemaining());
        assertEquals(3, output.success.getHunger());
        assertEquals(5, output.success.getHappiness());
        assertEquals(7, output.success.getHealth());
        assertNull(output.error);
    }

    @Test void foodCannotReduceHungerBelowZero() {
        data.stored = pet(1, 7);
        use("alice", "food");
        assertEquals(0, output.success.getHunger());
        assertEquals(1, data.quantity);
    }

    @Test void medicineHealsAndCapsHealthAtTen() {
        data.item = new Item("medicine", "Medicine", Item.Type.MEDICINE, 20, 5);
        data.stored = pet(6, 8);
        use("alice", "medicine");
        assertEquals(10, output.success.getHealth());
        assertEquals(6, output.success.getHunger());
        assertEquals(1, data.quantity);
    }

    @Test void missingLoginDoesNotAccessStorage() {
        use(null, "food");
        assertRejected("Please log in first.");
        assertEquals(0, data.reads);
    }

    @Test void missingItemSelectionDoesNotAccessStorage() {
        use("alice", " ");
        assertRejected("Please select an item.");
        assertEquals(0, data.reads);
    }

    @Test void requiresPetBeforeUsingItem() {
        data.stored = null;
        use("alice", "food");
        assertRejected("Please adopt a pet first.");
    }

    @Test void rejectsUnknownItem() {
        data.item = null;
        use("alice", "missing");
        assertRejected("This item is not available.");
    }

    @Test void cannotUseUnownedItem() {
        data.quantity = 0;
        use("alice", "food");
        assertRejected("You do not own this item.");
        assertEquals(6, data.stored.getHunger());
    }

    @Test void fullPetDoesNotConsumeFood() {
        data.stored = pet(0, 7);
        use("alice", "food");
        assertRejected("Your pet is already full.");
        assertEquals(2, data.quantity);
    }

    @Test void healthyPetDoesNotConsumeMedicine() {
        data.stored = pet(6, 10);
        data.item = new Item("medicine", "Medicine", Item.Type.MEDICINE, 20, 5);
        use("alice", "medicine");
        assertRejected("Your pet is already at full health.");
        assertEquals(2, data.quantity);
    }

    @Test void readFailureIsPresentedWithoutAttemptingCommit() {
        data.readFailure = new UncheckedIOException(new IOException("cannot read"));
        use("alice", "food");
        assertRejected("Could not update your pet's progress. Please try again.");
    }

    @Test void failedCommitDoesNotPresentSuccessOrConsumeItem() {
        data.commitFailure = new UncheckedIOException(new IOException("disk full"));
        use("alice", "food");
        assertEquals("Could not save your pet. The item was not consumed.", output.error);
        assertNull(output.success);
        assertEquals(1, data.commits);
        assertEquals(2, data.quantity);
        assertEquals(6, data.stored.getHunger());
    }

    @Test void changedInventoryAtCommitIsPresentedAsFailure() {
        data.commitFailure = new IllegalStateException("Item is no longer available.");
        use("alice", "food");
        assertEquals("Item is no longer available.", output.error);
        assertNull(output.success);
        assertEquals(2, data.quantity);
        assertEquals(6, data.stored.getHunger());
    }

    @Test void whitespaceAccountAndNullItemDoNotReadOrChangePet() {
        use("  ", "food");
        assertRejected("Please log in first.");
        use("alice", null);
        assertRejected("Please select an item.");
        assertEquals(0, data.reads);
        assertEquals(2, data.quantity);
        assertEquals(6, data.stored.getHunger());
    }

    @Test void invalidCommitIsReportedWithoutConsumingItem() {
        data.commitFailure = new IllegalArgumentException("Invalid item");
        use("alice", "food");
        assertEquals("Invalid item", output.error);
        assertNull(output.success);
        assertEquals(2, data.quantity);
        assertEquals(6, data.stored.getHunger());
    }

    private void use(String username, String itemId) {
        interactor.execute(new UsePetItemInputData(username, itemId));
    }
    private void assertRejected(String message) {
        assertEquals(message, output.error);
        assertNull(output.success);
        assertEquals(0, data.commits);
    }
    private static Pet pet(int hunger, int health) {
        return new Pet("alice", "Miso", Pet.Species.CAT, "cat.png", hunger, 5, health,
                Instant.parse("2026-11-30T12:00:00Z"));
    }
    private static class FakeData implements UsePetItemDataAccessInterface {
        Pet stored;
        Item item;
        int quantity;
        int reads;
        int commits;
        RuntimeException readFailure;
        RuntimeException commitFailure;
        @Override public Pet findByOwnerUsername(String username) {
            reads++;
            assertEquals("alice", username);
            if (readFailure != null) throw readFailure;
            return stored == null ? null : new Pet(stored.getOwnerUsername(), stored.getName(),
                    stored.getSpecies(), stored.getImageUrl(), stored.getHunger(),
                    stored.getHappiness(), stored.getHealth(), stored.getLastUpdated());
        }
        @Override public Item findItemById(String itemId) {
            if (item != null) assertEquals(item.getId(), itemId);
            return item;
        }
        @Override public int getPetItemQuantity(String username, String itemId) {
            assertEquals("alice", username);
            assertEquals(item.getId(), itemId);
            return quantity;
        }
        @Override public int savePetAndConsumeItem(Pet updatedPet, String itemId) {
            commits++;
            assertEquals("alice", updatedPet.getOwnerUsername());
            assertEquals(item.getId(), itemId);
            if (commitFailure != null) throw commitFailure;
            stored = updatedPet;
            return --quantity;
        }
    }
    private static class Output implements UsePetItemOutputBoundary {
        UsePetItemOutputData success;
        String error;
        @Override public void prepareSuccessView(UsePetItemOutputData data) { success = data; }
        @Override public void prepareFailView(String message) { error = message; }
    }
}
