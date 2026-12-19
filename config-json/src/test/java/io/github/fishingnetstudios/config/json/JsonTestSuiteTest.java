package io.github.fishingnetstudios.config.json;

import static org.junit.jupiter.api.Assertions.*;

import io.github.fishingnetstudios.config.json.error.MalformedJsonException;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class JsonTestSuiteTest {
  static Stream<Path> cases() throws IOException {
    return Files.list(Path.of("src/test/resources/JSONTestSuite/test_parsing"))
        .filter(path -> path.toString().endsWith(".json"))
        .sorted();
  }

  private static void parse(Path path) throws IOException {
    try (var reader = Files.newBufferedReader(path)) {
      new JsonParser(reader).parse();
    }
  }

  @ParameterizedTest
  @MethodSource("cases")
  void parseDocument(Path path) throws IOException {
    String name = path.getFileName().toString();
    try {
      parse(path);
      assertFalse(name.startsWith("n_"), "Accepted " + name);
    } catch (MalformedJsonException | MalformedInputException e) {
      if (!name.startsWith("n_") && !name.startsWith("i_")) throw e;
    }
  }
}
