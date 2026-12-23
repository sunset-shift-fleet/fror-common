package be.fror.common.base;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

/** Characterization tests for {@link Strings}. */
public class StringsCharacterizationTest {

  @Test
  public void nullAndEmpty() {
    assertEquals("", Strings.nullToEmpty(null));
    assertEquals("a", Strings.nullToEmpty("a"));
    assertNull(Strings.emptyToNull(""));
    assertNull(Strings.emptyToNull(null));
    assertEquals("a", Strings.emptyToNull("a"));
    assertTrue(Strings.isNullOrEmpty(null));
    assertTrue(Strings.isNullOrEmpty(""));
    assertFalse(Strings.isNullOrEmpty(" "));
  }

  @Test
  public void repeat() {
    assertEquals("", Strings.repeat("ab", 0));
    assertEquals("ab", Strings.repeat("ab", 1));
    assertEquals("ababab", Strings.repeat("ab", 3));
    assertEquals("aaaaa", Strings.repeat("a", 5));
    assertEquals("", Strings.repeat("", 10));
    assertEquals(14, Strings.repeat("ab", 7).length());
  }

  @Test
  public void repeatErrors() {
    try {
      Strings.repeat("a", -1);
      fail();
    } catch (IllegalArgumentException e) {
      assertEquals("Invalid count: -1", e.getMessage());
    }
    try {
      Strings.repeat(null, 1);
      fail();
    } catch (NullPointerException e) {
      // expected
    }
    try {
      Strings.repeat("abc", Integer.MAX_VALUE);
      fail();
    } catch (ArrayIndexOutOfBoundsException e) {
      assertEquals("Required array size too large: " + 3L * Integer.MAX_VALUE, e.getMessage());
    }
  }

  @Test
  public void removeDiacriticalMarks() {
    assertEquals("eaeiou", Strings.removeDiacriticalMarks("e\u00e0\u00ea\u00ee\u00f4\u00fc"));
    assertEquals("Cafe", Strings.removeDiacriticalMarks("Caf\u00e9"));
    assertEquals("plain", Strings.removeDiacriticalMarks("plain"));
    assertEquals("", Strings.removeDiacriticalMarks(""));
    assertEquals("fi", Strings.removeDiacriticalMarks("\ufb01"));
    try {
      Strings.removeDiacriticalMarks(null);
      fail();
    } catch (NullPointerException e) {
      assertEquals("str must not be null", e.getMessage());
    }
  }
}
