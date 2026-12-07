import entity.Pet;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

class PetDecayTest {

    @Test
    void statsChangeAfterTwoHours() {
        Instant start = Instant.parse("2026-01-01T00:00:00Z");
        Pet pet = new Pet(
                "testUser", "Buddy", Pet.Species.DOG,
                "test-image", 5, 5, 10, start
        );

        // Before two hours, nothing changes.
        assertFalse(pet.updateStats(start.plus(119, ChronoUnit.MINUTES)));
        assertEquals(5, pet.getHunger());
        assertEquals(5, pet.getHappiness());
        assertEquals(10, pet.getHealth());

        // At two hours, apply one interval.
        assertTrue(pet.updateStats(start.plus(2, ChronoUnit.HOURS)));
        assertEquals(6, pet.getHunger());
        assertEquals(4, pet.getHappiness());
        assertEquals(9, pet.getHealth());

        // Checking the same time again must not apply decay again.
        assertFalse(pet.updateStats(start.plus(2, ChronoUnit.HOURS)));
        assertEquals(6, pet.getHunger());
        assertEquals(4, pet.getHappiness());
        assertEquals(9, pet.getHealth());
    }

    @Test
    void keepsRemainingTimeAndLimitsStats() {
        Instant start = Instant.parse("2026-01-01T00:00:00Z");
        Pet pet = new Pet(
                "testUser", "Buddy", Pet.Species.DOG,
                "test-image", 5, 5, 10, start
        );

        // Five hours contains two complete intervals.
        pet.updateStats(start.plus(5, ChronoUnit.HOURS));
        assertEquals(7, pet.getHunger());
        assertEquals(3, pet.getHappiness());
        assertEquals(8, pet.getHealth());
        assertEquals(start.plus(4, ChronoUnit.HOURS),
                pet.getLastUpdated());

        // The leftover hour counts toward the next interval.
        pet.updateStats(start.plus(6, ChronoUnit.HOURS));
        assertEquals(8, pet.getHunger());
        assertEquals(2, pet.getHappiness());
        assertEquals(7, pet.getHealth());

        // A long absence must keep all attributes within 0–10.
        pet.updateStats(start.plus(100, ChronoUnit.HOURS));
        assertEquals(10, pet.getHunger());
        assertEquals(0, pet.getHappiness());
        assertEquals(0, pet.getHealth());
    }
}