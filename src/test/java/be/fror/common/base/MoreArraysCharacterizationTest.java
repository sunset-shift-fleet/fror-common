package be.fror.common.base;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;

import org.junit.Test;

/** Characterization tests for {@link MoreArrays}. */
public class MoreArraysCharacterizationTest {

  @Test
  public void appendObjects() {
    String[] a = new String[2];
    assertSame(a, MoreArrays.append(a, 0, "x"));
    assertArrayEquals(new String[] {"x", null}, a);
    String[] grown = MoreArrays.append(new String[] {"a", "b"}, 2, "c");
    assertEquals(16, grown.length);
    assertEquals(String[].class, grown.getClass());
    assertEquals("a", grown[0]);
    assertEquals("c", grown[2]);
  }

  @Test
  public void appendGrowthSizes() {
    assertEquals(16, MoreArrays.append(new int[0], 0, 1).length);
    assertEquals(16, MoreArrays.append(new int[8], 8, 1).length);
    assertEquals(16, MoreArrays.append(new int[9], 9, 1).length);
    assertEquals(16, MoreArrays.append(new int[15], 15, 1).length);
    assertEquals(32, MoreArrays.append(new int[16], 16, 1).length);
    assertEquals(32, MoreArrays.append(new int[17], 17, 1).length);
    assertEquals(64, MoreArrays.append(new int[32], 32, 1).length);
  }

  @Test
  public void appendPrimitives() {
    int[] i = MoreArrays.append(new int[] {1}, 1, 2);
    assertEquals(16, i.length);
    assertEquals(2, i[1]);
    long[] l = MoreArrays.append(new long[] {1L}, 1, 2L);
    assertEquals(2L, l[1]);
    assertEquals(1L, l[0]);
    boolean[] b = MoreArrays.append(new boolean[] {true}, 1, true);
    assertEquals(true, b[1]);
    assertEquals(16, b.length);
    int[] same = new int[3];
    assertSame(same, MoreArrays.append(same, 1, 7));
    assertEquals(7, same[1]);
    long[] sl = new long[3];
    assertSame(sl, MoreArrays.append(sl, 0, 7L));
    boolean[] sb = new boolean[3];
    assertSame(sb, MoreArrays.append(sb, 2, true));
  }

  @Test
  public void appendRejectsBadSize() {
    try {
      MoreArrays.append(new int[1], 2, 0);
      fail();
    } catch (IllegalArgumentException e) {
      // expected
    }
    try {
      MoreArrays.append(new String[1], 2, "a");
      fail();
    } catch (IllegalArgumentException e) {
      // expected
    }
    try {
      MoreArrays.append(new long[1], 2, 0L);
      fail();
    } catch (IllegalArgumentException e) {
      // expected
    }
    try {
      MoreArrays.append(new boolean[1], 2, true);
      fail();
    } catch (IllegalArgumentException e) {
      // expected
    }
  }

  @Test
  public void insertInPlace() {
    int[] a = {1, 3, 0, 0};
    assertSame(a, MoreArrays.insert(a, 2, 1, 2));
    assertArrayEquals(new int[] {1, 2, 3, 0}, a);
    String[] s = {"a", "c", null};
    assertSame(s, MoreArrays.insert(s, 2, 1, "b"));
    assertArrayEquals(new String[] {"a", "b", "c"}, s);
    long[] l = {1, 3, 0};
    assertSame(l, MoreArrays.insert(l, 2, 1, 2L));
    assertArrayEquals(new long[] {1, 2, 3}, l);
    boolean[] b = {true, false, false};
    assertSame(b, MoreArrays.insert(b, 1, 0, true));
    assertArrayEquals(new boolean[] {true, true, false}, b);
  }

  @Test
  public void insertGrows() {
    int[] a = MoreArrays.insert(new int[] {1, 3}, 2, 1, 2);
    assertEquals(16, a.length);
    assertArrayEquals(new int[] {1, 2, 3}, java.util.Arrays.copyOf(a, 3));
    String[] s = MoreArrays.insert(new String[] {"a", "c"}, 2, 1, "b");
    assertEquals(16, s.length);
    assertEquals("b", s[1]);
    assertEquals("c", s[2]);
    long[] l = MoreArrays.insert(new long[] {1, 3}, 2, 0, 9L);
    assertEquals(16, l.length);
    assertEquals(9L, l[0]);
    assertEquals(3L, l[2]);
    boolean[] b = MoreArrays.insert(new boolean[] {true}, 1, 0, false);
    assertEquals(16, b.length);
    assertEquals(false, b[0]);
    assertEquals(true, b[1]);
  }

  @Test
  public void insertRejectsBadSize() {
    try {
      MoreArrays.insert(new int[1], 2, 0, 0);
      fail();
    } catch (IllegalArgumentException e) {
      // expected
    }
    try {
      MoreArrays.insert(new String[1], 2, 0, "a");
      fail();
    } catch (IllegalArgumentException e) {
      // expected
    }
    try {
      MoreArrays.insert(new long[1], 2, 0, 0L);
      fail();
    } catch (IllegalArgumentException e) {
      // expected
    }
    try {
      MoreArrays.insert(new boolean[1], 2, 0, true);
      fail();
    } catch (IllegalArgumentException e) {
      // expected
    }
  }
}
