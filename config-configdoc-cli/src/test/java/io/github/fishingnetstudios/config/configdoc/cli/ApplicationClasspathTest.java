package io.github.fishingnetstudios.config.configdoc.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ApplicationClasspathTest {
  @TempDir Path directory;

  @Test
  void discoversFilteredClassesFromInputGlobOnly() throws Exception {
    Files.createDirectory(directory.resolve("modules"));
    writeClassIndex(
        "modules/input.jar", "demo/RootConfig.class", "demo/internal/HiddenConfig.class");
    writeClassIndex("dependency.jar", "demo/DependencyConfig.class");

    String request =
        "{\"configVersion\":\"1.0\",\"classpath\":{\"inputs\":[{\"glob\":\"modules/*.jar\"}],"
            + "\"dependencies\":[\"dependency.jar\"]},\"discovery\":{\"packages\":[{"
            + "\"name\":\"demo\",\"include\":[\"**/*Config\"],\"exclude\":[\"internal/**\"]}]}}";
    CliRequest config = CliRequest.read(new StringReader(request));
    assertEquals(
        Set.of("demo.RootConfig"),
        new ApplicationClasspath(config, directory).discover(config.packages));
  }

  @Test
  void rejectsNewerRequestBeforeResolvingPaths() {
    assertThrows(
        IllegalArgumentException.class,
        () -> CliRequest.read(new StringReader("{\"configVersion\":\"1.1\"}")));
  }

  private void writeClassIndex(String path, String... entries) throws Exception {
    try (var jar = new JarOutputStream(Files.newOutputStream(directory.resolve(path)))) {
      for (String entry : entries) {
        jar.putNextEntry(new JarEntry(entry));
        jar.closeEntry();
      }
    }
  }
}
