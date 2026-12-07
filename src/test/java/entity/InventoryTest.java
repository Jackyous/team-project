package entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class InventoryTest {
    @ParameterizedTest @NullAndEmptySource @ValueSource(strings = {"  ", "\t"})
    void requiresOwnerAndValidItemIds(String invalid) {
        assertThrows(IllegalArgumentException.class, () -> new Inventory(invalid));
        Inventory inventory = new Inventory("alice");
        assertThrows(IllegalArgumentException.class, () -> inventory.getQuantity(invalid));
        assertThrows(IllegalArgumentException.class, () -> inventory.addItem(invalid));
        assertThrows(IllegalArgumentException.class, () -> inventory.removeItem(invalid));
    }

    @Test void purchaseAndConsumptionKeepItemsAndOwnersSeparate() {
        Inventory alice = new Inventory("alice");
        Inventory bob = new Inventory("bob");
        assertEquals("alice", alice.getOwnerUsername());
        assertEquals(0, alice.getQuantity("food"));
        alice.addItem("food");
        alice.addItem("food");
        alice.addItem("medicine");
        alice.removeItem("food");
        assertEquals(1, alice.getQuantity("food"));
        alice.removeItem("food");
        assertEquals(0, alice.getQuantity("food"));
        assertThrows(IllegalStateException.class, () -> alice.removeItem("food"));
        assertEquals(0, alice.getQuantity("food"));
        assertEquals(1, alice.getQuantity("medicine"));
        assertEquals(0, bob.getQuantity("medicine"));
        alice.addItem("food");
        assertEquals(1, alice.getQuantity("food"));
    }
}
