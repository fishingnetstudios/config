package io.github.fishingnetstudios.config.configdoc.cli;

import io.github.fishingnetstudios.config.ConfigFactory;
import io.github.fishingnetstudios.config.configdoc.ConfigDocBuilder;
import io.github.fishingnetstudios.config.type.ComplexTypes;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Member;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashSet;
import java.util.Properties;
import java.util.Set;
import java.util.function.Supplier;

/** Entry point for the standalone ConfigDoc exporter. */
public final class ConfigDocCli {
  private ConfigDocCli() {}

  public static void main(String[] args) {
    System.exit(run(args, System.out, System.err));
  }

  static int run(String[] args, PrintStream output, PrintStream diagnostics) {
    try {
      if (args.length == 1 && args[0].equals("--help")) {
        output.println("Usage: java -jar configdoc-cli.jar --config <file|->");
        output.println("Use '-' to read a UTF-8 JSON request from stdin.");
        output.println("Other options: --help, --version");
        return 0;
      }
      if (args.length == 1 && args[0].equals("--version")) {
        output.println(
            "ConfigDoc CLI " + releaseVersion() + " (configVersion " + CliRequest.VERSION + ")");
        return 0;
      }
      if (args.length != 2 || !args[0].equals("--config")) {
        diagnostics.println("Usage: java -jar configdoc-cli.jar --config <file|->");
        return 2;
      }

      Path config = args[1].equals("-") ? null : Path.of(args[1]).toAbsolutePath().normalize();
      Path base = config == null ? Path.of("").toAbsolutePath() : config.getParent();
      CliRequest request;
      try (Reader reader =
          config == null
              ? new InputStreamReader(System.in, StandardCharsets.UTF_8)
              : Files.newBufferedReader(config, StandardCharsets.UTF_8)) {
        request = CliRequest.read(reader);
      }
      ApplicationClasspath classpath = new ApplicationClasspath(request, base);
      try (RelocatedCoreLoader loader = classpath.open(releaseVersion(), diagnostics)) {
        Thread thread = Thread.currentThread();
        ClassLoader previousLoader = thread.getContextClassLoader();
        try {
          thread.setContextClassLoader(loader);
          // Leave application logging on stderr through JVM shutdown.
          System.setOut(diagnostics);
          export(request, base, classpath, loader, output, diagnostics);
        } finally {
          thread.setContextClassLoader(previousLoader);
        }
      }
      return 0;
    } catch (Exception | LinkageError exception) {
      diagnostics.println("ConfigDoc CLI: " + describe(exception));
      return 1;
    }
  }

  private static void export(
      CliRequest request,
      Path base,
      ApplicationClasspath classpath,
      RelocatedCoreLoader loader,
      PrintStream output,
      PrintStream diagnostics)
      throws Exception {
    ConfigFactory factory = resolveFactory(request.factory, loader);
    ConfigDocBuilder builder =
        new ConfigDocBuilder(factory).withUnresolvedTypePredicate(loader::isUnresolved);
    Set<String> explicit = new LinkedHashSet<>(request.roots);
    for (String name : explicit) addRoot(builder, factory, load(name, loader), name);

    int discovered = 0;
    int skipped = 0;
    for (String name : classpath.discover(request.packages)) {
      if (explicit.contains(name)) continue;
      try {
        Class<?> type = load(name, loader);
        if (!eligible(type)) continue;
        addRoot(builder, factory, type, name);
        discovered++;
      } catch (Exception | LinkageError exception) {
        if (!request.skipErrors)
          throw new IllegalArgumentException("Cannot discover " + name, exception);
        diagnostics.println("Warning: skipping " + name + ": " + describe(exception));
        skipped++;
      }
    }
    if (explicit.isEmpty() && discovered == 0) {
      throw new IllegalArgumentException(
          "No resolved roots. Inputs "
              + classpath
              + ", package filters "
              + request.packages
              + ", skipped "
              + skipped);
    }

    if (request.output == null) {
      Writer writer = new OutputStreamWriter(output, StandardCharsets.UTF_8);
      builder.generate(writer, request.pretty);
      writer.flush();
      if (output.checkError()) throw new IOException("Could not write JSON to stdout");
    } else {
      writeFile(builder, base.resolve(request.output).normalize(), request.pretty);
    }
  }

  private static Class<?> load(String name, RelocatedCoreLoader loader)
      throws ClassNotFoundException {
    Class<?> type = Class.forName(name, false, loader);
    if (loader instanceof RelocatedCoreLoader
        && ((RelocatedCoreLoader) loader).isUnresolved(type)) {
      throw new ClassNotFoundException(name);
    }
    return type;
  }

  private static boolean eligible(Class<?> type) {
    return ComplexTypes.isNormalClassOrAbstract(type)
        && !type.isLocalClass()
        && (!type.isMemberClass() || Modifier.isStatic(type.getModifiers()));
  }

  private static void addRoot(
      ConfigDocBuilder builder, ConfigFactory factory, Class<?> type, String name) {
    try {
      var schema = factory.getSchema(type);
      schema.properties().size(); // Trigger the scanner's lazy effective-property resolution.
      builder.withSchema(schema);
    } catch (RuntimeException | LinkageError exception) {
      throw new IllegalArgumentException("Cannot scan root " + name, exception);
    }
  }

  private static ConfigFactory resolveFactory(
      CliRequest.Factory location, RelocatedCoreLoader loader) {
    if (location == null) return ConfigFactory.create().build();
    try {
      Class<?> owner = load(location.owner, loader);
      Object value;
      if (location.method) {
        var method = owner.getDeclaredMethod(location.member);
        validateMember(method, method.getReturnType());
        value = method.invoke(null);
      } else {
        var field = owner.getDeclaredField(location.member);
        validateMember(field, field.getType());
        value = field.get(null);
      }
      if (value instanceof Supplier<?>) value = ((Supplier<?>) value).get();
      if (value instanceof ConfigFactory) return (ConfigFactory) value;
      throw new IllegalArgumentException("Expected a non-null ConfigFactory result");
    } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
      Throwable cause =
          exception instanceof InvocationTargetException
              ? ((InvocationTargetException) exception).getTargetException()
              : exception;
      throw new IllegalArgumentException(
          "Cannot use factory " + location.owner + "#" + location.member, cause);
    }
  }

  private static <T extends AccessibleObject & Member> void validateMember(
      T member, Class<?> type) {
    if (!Modifier.isStatic(member.getModifiers())
        || (!ConfigFactory.class.isAssignableFrom(type)
            && !Supplier.class.isAssignableFrom(type))) {
      throw new IllegalArgumentException(
          "Factory must be static and provide ConfigFactory or Supplier<ConfigFactory>");
    }
    if (!member.trySetAccessible())
      throw new IllegalArgumentException("Factory member is inaccessible");
  }

  private static void writeFile(ConfigDocBuilder builder, Path output, boolean pretty)
      throws IOException {
    Files.createDirectories(output.getParent());
    Path temporary = Files.createTempFile(output.getParent(), ".configdoc-", ".json");
    try {
      try (Writer writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
        builder.generate(writer, pretty);
      }
      try {
        Files.move(
            temporary, output, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
      } catch (AtomicMoveNotSupportedException ignored) {
        Files.move(temporary, output, StandardCopyOption.REPLACE_EXISTING);
      }
    } finally {
      Files.deleteIfExists(temporary);
    }
  }

  private static String releaseVersion() throws IOException {
    Properties metadata = new Properties();
    try (var stream = ConfigDocCli.class.getResourceAsStream("/configdoc-cli.properties")) {
      if (stream == null) throw new IOException("CLI release metadata is missing");
      metadata.load(stream);
    }
    return metadata.getProperty("version");
  }

  private static String describe(Throwable failure) {
    StringBuilder message = new StringBuilder();
    for (Throwable cause = failure;
        cause != null && cause != cause.getCause();
        cause = cause.getCause()) {
      if (message.length() > 0) message.append(": ");
      message.append(
          cause.getMessage() == null ? cause.getClass().getSimpleName() : cause.getMessage());
    }
    return message.toString();
  }
}
