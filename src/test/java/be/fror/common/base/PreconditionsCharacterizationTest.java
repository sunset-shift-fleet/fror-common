package be.fror.common.base;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

import java.util.function.Predicate;

import org.junit.Test;

/** Characterization tests for {@link Preconditions}. */
public class PreconditionsCharacterizationTest {

  @Test
  public void checkNotNull_variants() {
    assertEquals("a", Preconditions.checkNotNull("a"));
    assertEquals("a", Preconditions.checkNotNull("a", (Object) "m"));
    assertEquals("a", Preconditions.checkNotNull("a", "m %s", 1));
    assertEquals("a", Preconditions.checkNotNull("a", () -> "m"));
    try {
      Preconditions.checkNotNull(null);
      fail();
    } catch (NullPointerException e) {
      assertNull(e.getMessage());
    }
    try {
      Preconditions.checkNotNull(null, (Object) "msg");
      fail();
    } catch (NullPointerException e) {
      assertEquals("msg", e.getMessage());
    }
    try {
      Preconditions.checkNotNull(null, "x=%s", 5);
      fail();
    } catch (NullPointerException e) {
      assertEquals("x=5", e.getMessage());
    }
    try {
      Preconditions.checkNotNull(null, () -> "sup");
      fail();
    } catch (NullPointerException e) {
      assertEquals("sup", e.getMessage());
    }
  }

  @Test
  public void checkArgument_boolean() {
    Preconditions.checkArgument(true);
    try {
      Preconditions.checkArgument(false);
      fail();
    } catch (IllegalArgumentException e) {
      assertNull(e.getMessage());
    }
    try {
      Preconditions.checkArgument(false, (Object) null);
      fail();
    } catch (IllegalArgumentException e) {
      assertEquals("null", e.getMessage());
    }
    try {
      Preconditions.checkArgument(false, "v=%s-%s", 1, "b");
      fail();
    } catch (IllegalArgumentException e) {
      assertEquals("v=1-b", e.getMessage());
    }
    try {
      Preconditions.checkArgument(false, () -> "sup");
      fail();
    } catch (IllegalArgumentException e) {
      assertEquals("sup", e.getMessage());
    }
  }

  @Test
  public void checkArgument_predicate() {
    Predicate<String> notEmpty = s -> !s.isEmpty();
    assertEquals("x", Preconditions.checkArgument("x", notEmpty));
    assertEquals("x", Preconditions.checkArgument("x", notEmpty, (Object) "m"));
    assertEquals("x", Preconditions.checkArgument("x", notEmpty, "m %s", 1));
    assertEquals("x", Preconditions.checkArgument("x", notEmpty, () -> "m"));
    try {
      Preconditions.checkArgument("", notEmpty);
      fail();
    } catch (IllegalArgumentException e) {
      assertNull(e.getMessage());
    }
    try {
      Preconditions.checkArgument("", notEmpty, (Object) "m");
      fail();
    } catch (IllegalArgumentException e) {
      assertEquals("m", e.getMessage());
    }
    try {
      Preconditions.checkArgument("", notEmpty, "m %s", 2);
      fail();
    } catch (IllegalArgumentException e) {
      assertEquals("m 2", e.getMessage());
    }
    try {
      Preconditions.checkArgument("", notEmpty, () -> "sup");
      fail();
    } catch (IllegalArgumentException e) {
      assertEquals("sup", e.getMessage());
    }
  }

  @Test
  public void checkState_variants() {
    Preconditions.checkState(true);
    try {
      Preconditions.checkState(false);
      fail();
    } catch (IllegalStateException e) {
      assertNull(e.getMessage());
    }
    try {
      Preconditions.checkState(false, (Object) "m");
      fail();
    } catch (IllegalStateException e) {
      assertEquals("m", e.getMessage());
    }
    try {
      Preconditions.checkState(false, "m%s", 3);
      fail();
    } catch (IllegalStateException e) {
      assertEquals("m3", e.getMessage());
    }
    try {
      Preconditions.checkState(false, () -> "sup");
      fail();
    } catch (IllegalStateException e) {
      assertEquals("sup", e.getMessage());
    }
  }

  @Test
  public void checkElementIndex() {
    assertEquals(0, Preconditions.checkElementIndex(0, 1));
    assertEquals(2, Preconditions.checkElementIndex(2, 3, "i"));
    try {
      Preconditions.checkElementIndex(3, 3);
      fail();
    } catch (IndexOutOfBoundsException e) {
      assertEquals("index (3) must be less than size (3)", e.getMessage());
    }
    try {
      Preconditions.checkElementIndex(4, 3, "pos");
      fail();
    } catch (IndexOutOfBoundsException e) {
      assertEquals("pos (4) must be less than size (3)", e.getMessage());
    }
  }

  /** Possible bug: Preconditions.java:157 formats the description with %d. */
  @Test
  public void checkElementIndex_negativeIndex_failsWithFormatException() {
    try {
      Preconditions.checkElementIndex(-1, 3);
      fail();
    } catch (java.util.IllegalFormatConversionException e) {
      // current behaviour
    }
  }

  @Test
  public void checkPositionIndex() {
    assertEquals(3, Preconditions.checkPositionIndex(3, 3));
    assertEquals(0, Preconditions.checkPositionIndex(0, 3, "p"));
    try {
      Preconditions.checkPositionIndex(-1, 3);
      fail();
    } catch (IndexOutOfBoundsException e) {
      assertEquals("index (-1) must not be negative", e.getMessage());
    }
    try {
      Preconditions.checkPositionIndex(4, 3, "p");
      fail();
    } catch (IndexOutOfBoundsException e) {
      assertEquals("p (4) must not be greater than size (3)", e.getMessage());
    }
  }

  @Test
  public void checkPositionIndexes() {
    Preconditions.checkPositionIndexes(0, 3, 3);
    Preconditions.checkPositionIndexes(2, 2, 3);
    try {
      Preconditions.checkPositionIndexes(-1, 2, 3);
      fail();
    } catch (IndexOutOfBoundsException e) {
      assertEquals("start index (-1) must not be negative", e.getMessage());
    }
    try {
      Preconditions.checkPositionIndexes(4, 5, 3);
      fail();
    } catch (IndexOutOfBoundsException e) {
      assertEquals("start index (4) must not be greater than size (3)", e.getMessage());
    }
    try {
      Preconditions.checkPositionIndexes(1, 4, 3);
      fail();
    } catch (IndexOutOfBoundsException e) {
      assertEquals("end index (4) must not be greater than size (3)", e.getMessage());
    }
    try {
      Preconditions.checkPositionIndexes(2, 1, 3);
      fail();
    } catch (IndexOutOfBoundsException e) {
      assertEquals("end index (1) must not be less than start index (2)", e.getMessage());
    }
  }
}
