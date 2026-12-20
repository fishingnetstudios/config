package io.github.fishingnetstudios.config.configdoc.cli;

import static org.junit.jupiter.api.Assertions.*;

import io.github.fishingnetstudios.config.ConfigFactory;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RelocatedCoreTest {
  @TempDir Path directory;

  @Test
  void relocatedFactoryAndAnnotationsUseBundledCore() throws Exception {
    Path factory =
        Files.writeString(
            directory.resolve("ConfigFactory.java"),
            "package demo.shaded; public class ConfigFactory {}");
    Path annotation =
        Files.writeString(
            directory.resolve("Describe.java"),
            "package demo.shaded.meta; import java.lang.annotation.*;"
                + " @Retention(RetentionPolicy.RUNTIME) public @interface Describe { String[]"
                + " value(); }");
    Path root =
        Files.writeString(
            directory.resolve("Root.java"),
            "package demo; public class Root {"
                + " @demo.shaded.meta.Describe(\"server address\") public String host;"
                + " public static demo.shaded.ConfigFactory factory() { return null; } }");
    assertEquals(
        0,
        ToolProvider.getSystemJavaCompiler()
            .run(
                null,
                null,
                null,
                "-d",
                directory.toString(),
                factory.toString(),
                annotation.toString(),
                root.toString()));

    Path jar = directory.resolve("application.jar");
    try (var out = new JarOutputStream(Files.newOutputStream(jar))) {
      for (String entry :
          new String[] {
            "demo/Root.class", "demo/shaded/ConfigFactory.class", "demo/shaded/meta/Describe.class"
          }) {
        out.putNextEntry(new JarEntry(entry));
        Files.copy(directory.resolve(entry), out);
        out.closeEntry();
      }
    }

    var diagnostics = new ByteArrayOutputStream();
    try (var loader = classpath("application.jar").open("1", new PrintStream(diagnostics))) {
      Class<?> type = loader.loadClass("demo.Root");
      assertSame(ConfigFactory.class, type.getMethod("factory").getReturnType());
      var schema = ConfigFactory.create().build().getSchema(type);
      assertEquals(java.util.List.of("server address"), schema.property("host").description());
    }
    assertTrue(diagnostics.toString().contains("cannot determine config-core version"));
  }

  @Test
  void checksOriginalMavenCoordinatesForRelocatedDirectory() throws Exception {
    Files.createDirectories(directory.resolve("demo/shaded"));
    Files.createFile(directory.resolve("demo/shaded/ConfigFactory.class"));
    Path metadata =
        directory.resolve(
            "META-INF/maven/io.github.fishingnetstudios.config/config-core/pom.properties");
    Files.createDirectories(metadata.getParent());
    Files.writeString(metadata, "version=2.0");
    var cp = classpath(".");
    var diagnostics = new ByteArrayOutputStream();
    try (var loader = cp.open("2.1", new PrintStream(diagnostics))) {
      assertSame(ConfigFactory.class, loader.loadClass(ConfigFactory.class.getName()));
      assertTrue(diagnostics.toString().contains("Warning: config-core version mismatch"));
      assertTrue(diagnostics.toString().contains("found 2.0, CLI bundles 2.1"));
    }
    diagnostics.reset();
    try (var loader = cp.open("2.0", new PrintStream(diagnostics))) {
      assertEquals(0, diagnostics.size());
    }
  }

  private ApplicationClasspath classpath(String input) throws Exception {
    String json =
        "{\"configVersion\":\"1.0\",\"classpath\":{\"corePackage\":\"demo.shaded\","
            + "\"inputs\":[\""
            + input
            + "\"]}}";
    return new ApplicationClasspath(CliRequest.read(new StringReader(json)), directory);
  }
}
