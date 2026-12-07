package entity;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ItemValidationTest {
  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {" ", "\t"})
  void requiresIdAndName(String value) {
    assertThrows(
        IllegalArgumentException.class, () -> new Item(value, "Food", Item.Type.FOOD, 1, 1));
    assertThrows(
        IllegalArgumentException.class, () -> new Item("food", value, Item.Type.FOOD, 1, 1));
  }

  @Test
  void requiresTypeAndPositivePriceAndEffect() {
    assertThrows(IllegalArgumentException.class, () -> new Item("food", "Food", null, 1, 1));
    for (int value : new int[] {0, -1}) {
      assertThrows(
          IllegalArgumentException.class, () -> new Item("food", "Food", Item.Type.FOOD, value, 1));
      assertThrows(
          IllegalArgumentException.class, () -> new Item("food", "Food", Item.Type.FOOD, 1, value));
    }
  }
}
