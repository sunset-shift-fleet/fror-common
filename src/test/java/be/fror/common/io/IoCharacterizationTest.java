package be.fror.common.io;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.net.URL;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.stream.Collectors;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * Characterization tests for the be.fror.common.io package.
 */
public class IoCharacterizationTest {

  @Rule
  public TemporaryFolder folder = new TemporaryFolder();

  @Test
  public void byteSourceWrapAndRead() {
    ByteSource s = ByteSource.wrap(new byte[] {1, 2, 3});
    assertArrayEquals(new byte[] {1, 2, 3}, s.read());
    assertEquals("ByteSource.wrap(bytes)", s.toString());
    assertEquals(0, ByteSource.empty().read().length);
    assertEquals("ByteSource.empty()", ByteSource.empty().toString());
    assertSame(ByteSource.empty(), ByteSource.empty());
    try {
      ByteSource.wrap(null);
      fail();
    } catch (NullPointerException e) {
      // expected
    }
  }

  @Test
  public void byteSourceCopyAndCharSource() {
    ByteArrayOutputStream bos = new ByteArrayOutputStream();
    ByteSink sink = new ByteSink() {
      @Override
      protected OutputStream doOpenStream() {
        return bos;
      }
    };
    assertEquals(3L, ByteSource.wrap(new byte[] {7, 8, 9}).copyTo(sink));
    assertArrayEquals(new byte[] {7, 8, 9}, bos.toByteArray());
    CharSource cs = ByteSource.wrap("h\u00e9llo".getBytes(StandardCharsets.UTF_8))
        .asCharSource(StandardCharsets.UTF_8);
    assertEquals("h\u00e9llo", cs.read());
    assertEquals("ByteSource.wrap(bytes).asCharSource(UTF-8)", cs.toString());
    try {
      ByteSource.empty().asCharSource(null);
      fail();
    } catch (NullPointerException e) {
      // expected
    }
  }

  @Test
  public void openStreamWrapsIOException() {
    ByteSource bad = new ByteSource() {
      @Override
      protected InputStream doOpenStream() throws IOException {
        throw new IOException("boom");
      }
    };
    try {
      bad.openStream();
      fail();
    } catch (UncheckedIOException e) {
      assertEquals("boom", e.getCause().getMessage());
    }
    try {
      bad.read();
      fail();
    } catch (UncheckedIOException e) {
      // expected
    }
    try {
      bad.copyTo(new ByteSink() {
        @Override
        protected OutputStream doOpenStream() {
          return new ByteArrayOutputStream();
        }
      });
      fail();
    } catch (UncheckedIOException e) {
      // expected
    }
  }

  @Test
  public void charSourceBasics() throws IOException {
    CharSource s = CharSource.wrap("a\nb\nc");
    assertEquals("a\nb\nc", s.read());
    assertEquals("CharSource.wrap(seq)", s.toString());
    assertEquals(Arrays.asList("a", "b", "c"), s.readLines().collect(Collectors.toList()));
    assertEquals("", CharSource.empty().read());
    assertEquals("CharSource.empty()", CharSource.empty().toString());
    assertTrue(CharSource.empty().readLines().collect(Collectors.toList()).isEmpty());
    StringBuilder sb = new StringBuilder();
    assertEquals(5L, s.copyTo(sb));
    assertEquals("a\nb\nc", sb.toString());
    assertEquals("a", s.openBufferedStream().readLine());
    StringWriter sw = new StringWriter();
    CharSink sink = new CharSink() {
      @Override
      protected Writer doOpenStream() {
        return sw;
      }
    };
    assertEquals(5L, s.copyTo(sink));
    assertEquals("a\nb\nc", sw.toString());
    try {
      CharSource.wrap(null);
      fail();
    } catch (NullPointerException e) {
      // expected
    }
  }

  @Test
  public void charSequenceReader() throws IOException {
    CharSequenceReader r = new CharSequenceReader("abcdef");
    assertTrue(r.markSupported());
    assertTrue(r.ready());
    assertEquals('a', r.read());
    r.mark(10);
    char[] buf = new char[4];
    assertEquals(3, r.read(buf, 0, 3));
    assertEquals("bcd", new String(buf, 0, 3));
    r.reset();
    assertEquals(2, r.skip(2));
    assertEquals('d', r.read());
    CharBuffer cb = CharBuffer.allocate(10);
    assertEquals(2, r.read(cb));
    assertEquals(-1, r.read(cb));
    assertEquals(-1, r.read());
    assertEquals(-1, r.read(buf, 0, 1));
    assertEquals(0, r.skip(5));
    try {
      r.skip(-1);
      fail();
    } catch (IllegalArgumentException e) {
      assertEquals("n (-1) may not be negative", e.getMessage());
    }
    try {
      r.mark(-1);
      fail();
    } catch (IllegalArgumentException e) {
      assertEquals("readAheadLimit (-1) may not be negative", e.getMessage());
    }
    try {
      r.read(buf, 3, 4);
      fail();
    } catch (IndexOutOfBoundsException e) {
      // expected
    }
    r.close();
    try {
      r.read();
      fail();
    } catch (IOException e) {
      assertEquals("reader closed", e.getMessage());
    }
    try {
      new CharSequenceReader(null);
      fail();
    } catch (NullPointerException e) {
      // expected
    }
  }

  @Test
  public void byteStreams() throws IOException {
    byte[] src = {1, 2, 3, 4};
    byte[] dst = new byte[4];
    assertSame(dst, ByteStreams.readFully(new ByteArrayInputStream(src), dst));
    assertArrayEquals(src, dst);
    assertEquals(2, ByteStreams.read(new ByteArrayInputStream(src), new byte[5], 1, 2));
    assertEquals(4, ByteStreams.read(new ByteArrayInputStream(src), new byte[8], 0, 8));
    try {
      ByteStreams.readFully(new ByteArrayInputStream(src), new byte[6]);
      fail();
    } catch (EOFException e) {
      assertEquals("reached end of stream after reading 4 bytes; 6 bytes expected", e.getMessage());
    }
    try {
      ByteStreams.read(new ByteArrayInputStream(src), dst, 0, -1);
      fail();
    } catch (IndexOutOfBoundsException e) {
      assertEquals("len is negative", e.getMessage());
    }
    try {
      ByteStreams.read(null, dst, 0, 1);
      fail();
    } catch (NullPointerException e) {
      // expected
    }
  }

  @Test
  public void largeCopyCrossesBufferBoundaries() {
    byte[] big = new byte[20000];
    for (int i = 0; i < big.length; i++) {
      big[i] = (byte) i;
    }
    assertArrayEquals(big, ByteSource.wrap(big).read());
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < 5000; i++) {
      sb.append((char) ('a' + i % 26));
    }
    assertEquals(sb.toString(), CharSource.wrap(sb).read());
    assertEquals(5000L, CharSource.wrap(sb).copyTo(new StringBuilder()));
  }

  @Test
  public void moreFilesRoundTrip() throws IOException {
    File f = folder.newFile("a.txt");
    MoreFiles.asByteSink(f.toPath()).asCharSink(StandardCharsets.UTF_8).openStream().close();
    try (Writer w = MoreFiles.asCharSink(f.toPath(), StandardCharsets.UTF_8).openStream()) {
      w.write("line1\nline2");
    }
    assertEquals("line1\nline2", MoreFiles.asCharSource(f.toPath(), StandardCharsets.UTF_8).read());
    assertArrayEquals("line1\nline2".getBytes(StandardCharsets.UTF_8),
        MoreFiles.asByteSource(f.toPath()).read());
    try (OutputStream o = MoreFiles.asByteSink(f.toPath(), StandardOpenOption.APPEND).openStream()) {
      o.write('!');
    }
    assertEquals("line1\nline2!", new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8));
    assertTrue(MoreFiles.asByteSink(f.toPath(), StandardOpenOption.APPEND).toString()
        .endsWith(", [APPEND])"));
    assertTrue(MoreFiles.asByteSource(f.toPath()).toString().startsWith("MoreFiles.asByteSource("));
  }

  @Test
  public void moreFilesErrors() throws IOException {
    File missing = new File(folder.getRoot(), "missing.txt");
    try {
      MoreFiles.asByteSource(missing.toPath()).read();
      fail();
    } catch (UncheckedIOException e) {
      // expected
    }
    try {
      MoreFiles.asByteSource(null);
      fail();
    } catch (NullPointerException e) {
      // expected
    }
    try {
      MoreFiles.asByteSink(missing.toPath(), (java.nio.file.OpenOption) null);
      fail();
    } catch (NullPointerException e) {
      // expected
    }
  }

  @Test
  public void resources() throws IOException {
    File f = folder.newFile("r.txt");
    Files.write(f.toPath(), "res".getBytes(StandardCharsets.UTF_8));
    URL url = f.toURI().toURL();
    assertArrayEquals("res".getBytes(StandardCharsets.UTF_8), Resources.asByteSource(url).read());
    assertEquals("res", Resources.asCharSource(url, StandardCharsets.UTF_8).read());
    assertTrue(Resources.asByteSource(url).toString().startsWith("Resources.asByteSource("));
    try {
      Resources.getResource("no/such/resource.txt");
      fail();
    } catch (IllegalArgumentException e) {
      assertEquals("resource no/such/resource.txt not found.", e.getMessage());
    }
    try {
      Resources.getResource(Resources.class, "nope.txt");
      fail();
    } catch (IllegalArgumentException e) {
      assertEquals("resource nope.txt relative to be.fror.common.io.Resources not found.", e.getMessage());
    }
    Reader r = CharSource.wrap("x").openStream();
    assertEquals('x', r.read());
  }
}
