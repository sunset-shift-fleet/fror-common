package be.fror.common.primitives;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.junit.Test;

/** Characterization tests for {@link Ints}. */
public class IntsCharacterizationTest {

  @Test
  public void fromBytes() {
    assertEquals(0x01020304, Ints.fromBytes((byte) 1, (byte) 2, (byte) 3, (byte) 4));
    assertEquals(-1, Ints.fromBytes((byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF));
    assertEquals(0x80000000, Ints.fromBytes((byte) 0x80, (byte) 0, (byte) 0, (byte) 0));
  }

  @Test
  public void endianness() {
    byte[] b = {1, 2, 3, 4, 5};
    assertEquals(0x01020304, Ints.fromBigEndianByteArray(b));
    assertEquals(0x04030201, Ints.fromLittleEndianByteArray(b));
  }

  @Test
  public void arrayTooSmall() {
    try {
      Ints.fromBigEndianByteArray(new byte[3]);
      fail();
    } catch (IllegalArgumentException e) {
      assertEquals("array too small: 3 < 4", e.getMessage());
    }
    try {
      Ints.fromLittleEndianByteArray(new byte[0]);
      fail();
    } catch (IllegalArgumentException e) {
      assertEquals("array too small: 0 < 4", e.getMessage());
    }
  }
}
