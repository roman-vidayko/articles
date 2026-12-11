package com.vidayko.tax;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import java.io.*;

import static com.vidayko.TestUtils.readBytesFromFile;
import static org.junit.jupiter.api.Assertions.*;

class ApplicationTest {

  @Test
  void integration_test() throws Exception {
    byte[] inputBytes = readBytesFromFile(this.getClass(),
        "testcases/com/vidayko/tax/ApplicationTest/input.txt");
    byte[] expectedBytes = readBytesFromFile(this.getClass(),
        "testcases/com/vidayko/tax/ApplicationTest/output.txt");

    String actual = runCli(new String(inputBytes, StandardCharsets.UTF_8));

    assertArrayEquals(expectedBytes, actual.getBytes(StandardCharsets.UTF_8));
  }

  @Test
  void integration_test_shouldStopOnEmptyLine() throws Exception {
    String input = "[{\"operation\":\"buy\",\"unit-cost\":10.00,\"quantity\":100}]\n\n"
        + "[{\"operation\":\"buy\",\"unit-cost\":20.00,\"quantity\":100}]\n";

    String actual = runCli(input);

    assertEquals("[{\"tax\": 0.0}]\n", actual);
  }

  @Test
  void integration_test_shouldOutputTwoDecimalTax() throws Exception {
    String input = "[{\"operation\":\"buy\",\"unit-cost\":20000.00,\"quantity\":1},"
        + "{\"operation\":\"sell\",\"unit-cost\":20006.85,\"quantity\":1}]\n";

    String actual = runCli(input);

    assertEquals("[{\"tax\": 0.0},{\"tax\": 1.37}]\n", actual);
  }

  private static String runCli(String input) throws Exception {
    InputStream originalIn = System.in;
    PrintStream originalOut = System.out;

    ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
    ByteArrayOutputStream out = new ByteArrayOutputStream();

    System.setIn(in);
    System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));

    try {
      Application.main(new String[0]);
    } finally {
      System.setIn(originalIn);
      System.setOut(originalOut);
    }

    return out.toString(StandardCharsets.UTF_8);
  }

}
