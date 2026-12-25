import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MainTest {
  private final InputStream originalIn = System.in;
  private final PrintStream originalOut = System.out;
  private ByteArrayOutputStream output;

  @BeforeEach
  void captureOutput() {
    output = new ByteArrayOutputStream();
    System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
  }

  @AfterEach
  void restoreStreams() {
    System.setIn(originalIn);
    System.setOut(originalOut);
  }

  private String run(String input) {
    System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
    Main.main(new String[0]);
    return output.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
  }

  @Test
  void solvesTwoDistinctRealRoots() {
    assertEquals("D = 1.0\nx1 = -1.0\nx2 = -2.0\n", run("1 3 2"));
  }

  @Test
  void solvesRepeatedRoot() {
    assertEquals("D = 0.0\nx = -2.0\n", run("1 4 4"));
  }

  @Test
  void reportsNoRealRoots() {
    assertEquals("D = -4.0\nДействительных корней нет\n", run("1 0 1"));
  }

  @Test
  void handlesLinearEquation() {
    assertEquals("Линейное уравнение\nx = 2.0\n", run("0 2 -4"));
  }

  @Test
  void handlesDegenerateEquation() {
    assertEquals("Бесконечно много решений\n", run("0 0 0"));
  }
}
