package io.github.fishingnetstudios.config.configdoc.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;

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

  @Test
  void exportsMissingFieldTypesAsLeavesWhenEnabled() throws Exception {
    ClassWriter root = new ClassWriter(0);
    root.visit(Opcodes.V11, Opcodes.ACC_PUBLIC, "demo/Root", null, "java/lang/Object", null);
    root.visitField(Opcodes.ACC_PUBLIC, "direct", "Lvendor/Missing;", null, null).visitEnd();
    root.visitField(
            Opcodes.ACC_PUBLIC,
            "items",
            "Ljava/util/Map;",
            "Ljava/util/Map<Lvendor/Missing;Ldemo/Present;>;",
            null)
        .visitEnd();
    root.visitEnd();
    ClassWriter present = new ClassWriter(0);
    present.visit(Opcodes.V11, Opcodes.ACC_PUBLIC, "demo/Present", null, "java/lang/Object", null);
    present.visitField(Opcodes.ACC_PUBLIC, "capacity", "I", null, null).visitEnd();
    present.visitEnd();
    Path packageDir = Files.createDirectory(directory.resolve("demo"));
    Files.write(packageDir.resolve("Root.class"), root.toByteArray());
    Files.write(packageDir.resolve("Present.class"), present.toByteArray());

    Path config = directory.resolve("request.json");
    String request =
        "{\"configVersion\":\"1.0\",\"classpath\":{\"inputs\":[\".\"],"
            + "\"allowMissingTypes\":%s},\"discovery\":{\"roots\":[\"demo.Root\"]}}";
    var json = new ByteArrayOutputStream();
    var warnings = new ByteArrayOutputStream();
    try (PrintStream output = new PrintStream(json, true, StandardCharsets.UTF_8);
        PrintStream diagnostics = new PrintStream(warnings, true, StandardCharsets.UTF_8)) {
      PrintStream originalOut = System.out;
      try {
        Files.writeString(config, String.format(request, false));
        assertEquals(
            1, ConfigDocCli.run(new String[] {"--config", config.toString()}, output, diagnostics));
        assertEquals(0, json.size());
        warnings.reset();
        Files.writeString(config, String.format(request, true));
        assertEquals(
            0, ConfigDocCli.run(new String[] {"--config", config.toString()}, output, diagnostics));
      } finally {
        System.setOut(originalOut);
      }
    }

    String model = json.toString(StandardCharsets.UTF_8);
    assertTrue(model.contains("\"name\":\"vendor.Missing\",\"unresolved\":true"), model);
    assertTrue(model.contains("\"name\":\"capacity\""), model);
    assertTrue(model.contains("\"path\":[1]"), model);
    assertFalse(model.contains("\"path\":[0]"), model);
    assertFalse(model.contains("\"path\":[]"), model);
    assertTrue(
        warnings.toString(StandardCharsets.UTF_8).contains("missing field type vendor.Missing"));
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
