package be.fror.common.collection;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Characterization tests for {@link SparseArray}. */
public class SparseArrayCharacterizationTest {

  @Test
  public void emptyArray() {
    SparseArray<String> a = SparseArray.create();
    assertTrue(a.isEmpty());
    assertEquals(0, a.size());
    assertNull(a.get(1));
    assertEquals("d", a.get(1, "d"));
  }

  @Test
  public void putGetOverwrite() {
    SparseArray<String> a = SparseArray.create();
    a.put(5, "five");
    a.put(1, "one");
    a.put(3, "three");
    assertEquals(3, a.size());
    assertEquals("one", a.get(1));
    assertEquals("three", a.get(3));
    assertEquals("five", a.get(5));
    a.put(3, "THREE");
    assertEquals(3, a.size());
    assertEquals("THREE", a.get(3));
    assertEquals("x", a.get(2, "x"));
    assertFalse(a.isEmpty());
  }

  @Test
  public void removeAndReuse() {
    SparseArray<String> a = SparseArray.create();
    a.put(1, "a");
    a.put(2, "b");
    a.remove(1);
    assertNull(a.get(1));
    assertEquals("b", a.get(2));
    assertEquals(1, a.size());
    a.remove(99);
    a.remove(1);
    assertEquals(1, a.size());
    a.put(1, "again");
    assertEquals("again", a.get(1));
    assertEquals(2, a.size());
  }

  @Test
  public void growsBeyondInitialCapacity() {
    SparseArray<Integer> a = SparseArray.create();
    for (int i = 0; i < 100; i++) {
      a.put(i * 2, i);
    }
    assertEquals(100, a.size());
    for (int i = 0; i < 100; i++) {
      assertEquals(Integer.valueOf(i), a.get(i * 2));
      assertNull(a.get(i * 2 + 1));
    }
  }

  @Test
  public void clear() {
    SparseArray<String> a = SparseArray.create();
    a.put(1, "a");
    a.put(2, "b");
    a.remove(1);
    a.clear();
    assertTrue(a.isEmpty());
    assertNull(a.get(2));
    a.put(2, "c");
    assertEquals("c", a.get(2));
    assertEquals(1, a.size());
  }
}
