package use_case.adopt_pet;

import entity.Pet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.io.UncheckedIOException;
import static org.junit.jupiter.api.Assertions.*;

class AdoptPetInteractorTest {
    private FakePets pets;
    private Output output;
    private AdoptPetInteractor interactor;

    @BeforeEach void setUp() {
        pets = new FakePets();
        output = new Output();
        interactor = new AdoptPetInteractor(pets, output);
    }

    @Test void adoptsDogAndTrimsNameBeforeSaving() {
        execute("alice", "DOG", "  Biscuit  ", "https://example.test/dog.png");
        assertEquals(1, pets.saves);
        assertEquals("alice", pets.saved.getOwnerUsername());
        assertEquals("Biscuit", pets.saved.getName());
        assertEquals(Pet.Species.DOG, pets.saved.getSpecies());
        assertNotNull(output.success);
        assertEquals("Biscuit", output.success.getPetName());
        assertEquals("DOG", output.success.getSpecies());
        assertEquals("https://example.test/dog.png", output.success.getImageUrl());
        assertEquals(5, output.success.getHunger());
        assertEquals(5, output.success.getHappiness());
        assertEquals(10, output.success.getHealth());
        assertNull(output.error);
    }

    @Test void canAdoptCat() {
        execute("alice", "CAT", "Miso", "cat.png");
        assertEquals(Pet.Species.CAT, pets.saved.getSpecies());
        assertEquals("CAT", output.success.getSpecies());
    }

    @Test void requiresSignedInUserBeforeReadingStorage() {
        execute(" ", "DOG", "Biscuit", "dog.png");
        assertEquals(0, pets.reads);
        assertRejected("Please log in before adopting.");
    }

    @Test void cannotReplaceAnExistingPet() {
        pets.existing = new Pet("alice", "Original", Pet.Species.CAT, "cat.png");
        execute("alice", "DOG", "Replacement", "dog.png");
        assertRejected("You already have a pet.");
        assertEquals("Original", pets.existing.getName());
    }

    @Test void rejectsUnsupportedSpecies() {
        execute("alice", "RABBIT", "Biscuit", "pet.png");
        assertRejected("Please choose DOG or CAT.");
    }

    @Test void rejectsBlankPetName() {
        execute("alice", "DOG", "  ", "dog.png");
        assertRejected("Please enter a pet name.");
    }

    @Test void rejectsMissingPicture() {
        execute("alice", "DOG", "Biscuit", null);
        assertRejected("Please choose a picture.");
    }

    @Test void storageReadFailureDoesNotAttemptAdoption() {
        pets.readFailure = new UncheckedIOException(new IOException("unavailable"));
        execute("alice", "DOG", "Biscuit", "dog.png");
        assertRejected("Could not check your saved pet. Please try again.");
    }

    @Test void storageWriteFailureDoesNotPresentSuccess() {
        pets.saveFailure = new UncheckedIOException(new IOException("disk full"));
        execute("alice", "DOG", "Biscuit", "dog.png");
        assertEquals(1, pets.saves);
        assertNull(pets.saved);
        assertNull(output.success);
        assertEquals("Could not save your pet. Please try again.", output.error);
    }

    @Test void rejectsNullUserWithoutReadingStorage() {
        execute(null, "CAT", "Miso", "cat.png");
        assertRejected("Please log in before adopting.");
        assertEquals(0, pets.reads);
    }

    @Test void rejectsNullNameAndBlankPictureWithoutSaving() {
        execute("alice", "CAT", null, "cat.png");
        assertRejected("Please enter a pet name.");
        execute("alice", "CAT", "Miso", "  ");
        assertRejected("Please choose a picture.");
    }

    @Test void conflictingSaveIsNotReportedAsSuccessfulAdoption() {
        pets.saveFailure = new IllegalStateException("Already adopted concurrently");
        execute("alice", "CAT", "Miso", "cat.png");
        assertEquals(1, pets.saves);
        assertNull(pets.saved);
        assertNull(output.success);
        assertEquals("Could not save your pet. Please try again.", output.error);
    }

    private void execute(String user, String species, String name, String image) {
        interactor.execute(new AdoptPetInputData(user, species, name, image));
    }
    private void assertRejected(String message) {
        assertEquals(message, output.error);
        assertNull(output.success);
        assertEquals(0, pets.saves);
    }
    private static class FakePets implements AdoptPetDataAccessInterface {
        Pet existing;
        Pet saved;
        int reads;
        int saves;
        RuntimeException readFailure;
        RuntimeException saveFailure;
        @Override public Pet findByOwnerUsername(String username) {
            reads++;
            assertEquals("alice", username);
            if (readFailure != null) throw readFailure;
            return existing;
        }
        @Override public void save(Pet pet) {
            saves++;
            if (saveFailure != null) throw saveFailure;
            saved = pet;
        }
    }
    private static class Output implements AdoptPetOutputBoundary {
        AdoptPetOutputData success;
        String error;
        @Override public void prepareSuccessView(AdoptPetOutputData data) { success = data; }
        @Override public void prepareFailView(String message) { error = message; }
    }
}
