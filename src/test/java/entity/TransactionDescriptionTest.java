package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class TransactionDescriptionTest {
  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {" ", "\t\r\n", "\u00a0\u2003\u3000"})
  void rejectsEmptyAndUnicodeWhitespace(String value) {
    assertThrows(IllegalArgumentException.class, () -> TransactionDescription.requireValid(value));
    assertEquals(0, TransactionDescription.length(value));
  }

  @Test
  void trimsEdgesButPreservesInternalSpacesAndNormalizesLineEndings() {
    String text = "\u00a0  점심  lunch\r\nLine two\rLine three \t";
    String expected = "점심  lunch\nLine two\nLine three";
    assertEquals(expected, TransactionDescription.requireValid(text));
    assertEquals(
        expected.codePointCount(0, expected.length()), TransactionDescription.length(text));
  }

  @Test
  void exactlyTwoHundredCodePointsAreAllowedIncludingEmoji() {
    String text = "😀".repeat(200);
    assertEquals(400, text.length());
    assertEquals(200, TransactionDescription.length(" \n" + text + "\t"));
    assertEquals(text, TransactionDescription.requireValid(text));
    assertThrows(
        IllegalArgumentException.class, () -> TransactionDescription.requireValid(text + "a"));
  }

  @Test
  void treatsMarkupPunctuationAndUnicodeAsLiteralText() {
    String text = "<html><b>밥 & coffee ☕😀</b>\n\"gift\" \\ / % $";
    assertEquals(text, TransactionDescription.requireValid(text));
  }
}
