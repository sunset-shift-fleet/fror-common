package be.fror.common.collection;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.stream.Collectors;

import org.junit.Test;

/** Characterization tests for {@link MoreEnums}. */
public class MoreEnumsCharacterizationTest {

  enum Color { RED, GREEN, BLUE }

  enum Empty { }

  @Test
  public void streamInDeclarationOrder() {
    assertEquals(Arrays.asList(Color.RED, Color.GREEN, Color.BLUE),
        MoreEnums.stream(Color.class).collect(Collectors.toList()));
    assertEquals(0, MoreEnums.stream(Empty.class).count());
  }
}
