package entity;

import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class PetValidationTest {
    private final Instant start = Instant.parse("2026-12-07T00:00:00Z");

    @ParameterizedTest @ValueSource(ints = {-1, 11})
    void rejectsEachOutOfRangeStat(int value) {
        assertThrows(IllegalArgumentException.class, () -> pet(value, 5, 5, start));
        assertThrows(IllegalArgumentException.class, () -> pet(5, value, 5, start));
        assertThrows(IllegalArgumentException.class, () -> pet(5, 5, value, start));
    }

    @Test void requiresTimestampsAndIgnoresBackwardsClock() {
        assertThrows(IllegalArgumentException.class, () -> pet(5, 5, 5, null));
        Pet pet = pet(5, 5, 5, start);
        assertThrows(IllegalArgumentException.class, () -> pet.updateStats(null));
        assertFalse(pet.updateStats(start.minusSeconds(7200)));
        assertEquals(start, pet.getLastUpdated());
        assertEquals(5, pet.getHunger());
        assertEquals(5, pet.getHappiness());
        assertEquals(5, pet.getHealth());
    }

    @Test void careClampsStatsWithoutOverflowOrResettingDecayClock() {
        Pet pet = pet(5, 5, 5, start);
        pet.play(2);
        assertEquals(7, pet.getHappiness());
        pet.feed(Integer.MAX_VALUE);
        pet.play(Integer.MAX_VALUE);
        pet.heal(Integer.MAX_VALUE);
        assertEquals(0, pet.getHunger());
        assertEquals(10, pet.getHappiness());
        assertEquals(10, pet.getHealth());
        pet.feed(1);
        pet.play(1);
        pet.heal(1);
        assertEquals(0, pet.getHunger());
        assertEquals(10, pet.getHappiness());
        assertEquals(10, pet.getHealth());
        assertEquals(start, pet.getLastUpdated());
    }

    @ParameterizedTest @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
    void invalidCareDoesNotMutateStats(int amount) {
        Pet pet = pet(5, 5, 5, start);
        assertThrows(IllegalArgumentException.class, () -> pet.feed(amount));
        assertThrows(IllegalArgumentException.class, () -> pet.play(amount));
        assertThrows(IllegalArgumentException.class, () -> pet.heal(amount));
        assertEquals(5, pet.getHunger());
        assertEquals(5, pet.getHappiness());
        assertEquals(5, pet.getHealth());
    }

    private static Pet pet(int hunger, int happiness, int health, Instant time) {
        return new Pet("alice", "Miso", Pet.Species.CAT, "cat.png", hunger, happiness, health, time);
    }
}
