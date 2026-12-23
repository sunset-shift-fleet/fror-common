package be.fror.common.base;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

/** Characterization tests for {@link Throwables}. */
public class ThrowablesCharacterizationTest {

  @Test
  public void propagateIfInstanceOf() throws IOException {
    Throwables.propagateIfInstanceOf(null, IOException.class);
    Throwables.propagateIfInstanceOf(new IllegalStateException(), IOException.class);
    IOException e = new IOException("x");
    try {
      Throwables.propagateIfInstanceOf(e, IOException.class);
      fail();
    } catch (IOException thrown) {
      assertSame(e, thrown);
    }
  }

  @Test
  public void propagateIfPossible() {
    Throwables.propagateIfPossible(null);
    Throwables.propagateIfPossible(new Exception());
    RuntimeException r = new RuntimeException();
    try {
      Throwables.propagateIfPossible(r);
      fail();
    } catch (RuntimeException thrown) {
      assertSame(r, thrown);
    }
    Error err = new Error();
    try {
      Throwables.propagateIfPossible(err);
      fail();
    } catch (Error thrown) {
      assertSame(err, thrown);
    }
  }

  @Test
  public void propagateIfPossibleWithDeclaredType() throws IOException {
    IOException io = new IOException();
    try {
      Throwables.propagateIfPossible(io, IOException.class);
      fail();
    } catch (IOException thrown) {
      assertSame(io, thrown);
    }
    Throwables.propagateIfPossible(new Exception(), IOException.class);
    IllegalStateException ise = new IllegalStateException();
    try {
      Throwables.propagateIfPossible(ise, IOException.class);
      fail();
    } catch (IllegalStateException thrown) {
      assertSame(ise, thrown);
    }
  }

  @Test
  public void propagateIfPossibleWithTwoDeclaredTypes() throws Exception {
    IOException io = new IOException();
    try {
      Throwables.propagateIfPossible(io, IOException.class, InterruptedException.class);
      fail();
    } catch (IOException thrown) {
      assertSame(io, thrown);
    }
    InterruptedException ie = new InterruptedException();
    try {
      Throwables.propagateIfPossible(ie, IOException.class, InterruptedException.class);
      fail();
    } catch (InterruptedException thrown) {
      assertSame(ie, thrown);
    }
    try {
      Throwables.propagateIfPossible(io, IOException.class, null);
      fail();
    } catch (NullPointerException expected) {
      // declaredType2 is checked first
    }
    Throwables.propagateIfPossible(null, IOException.class, InterruptedException.class);
  }

  @Test
  public void propagate() {
    Exception checked = new Exception("c");
    try {
      Throwables.propagate(checked);
      fail();
    } catch (RuntimeException e) {
      assertSame(checked, e.getCause());
    }
    IllegalStateException r = new IllegalStateException();
    try {
      Throwables.propagate(r);
      fail();
    } catch (IllegalStateException e) {
      assertSame(r, e);
    }
    try {
      Throwables.propagate(null);
      fail();
    } catch (NullPointerException e) {
      // expected
    }
  }

  @Test
  public void rootCauseAndChain() {
    Throwable root = new Exception("root");
    Throwable mid = new Exception("mid", root);
    Throwable top = new Exception("top", mid);
    assertSame(root, Throwables.getRootCause(top));
    assertSame(root, Throwables.getRootCause(root));
    List<Throwable> chain = Throwables.getCausalChain(top);
    assertEquals(Arrays.asList(top, mid, root), chain);
    try {
      chain.add(top);
      fail();
    } catch (UnsupportedOperationException e) {
      // expected
    }
    try {
      Throwables.getCausalChain(null);
      fail();
    } catch (NullPointerException e) {
      // expected
    }
  }

  @Test
  public void stackTraceAsString() {
    String s = Throwables.getStackTraceAsString(new IllegalStateException("boom"));
    assertTrue(s.startsWith("java.lang.IllegalStateException: boom"));
    assertTrue(s.contains("stackTraceAsString"));
  }
}
