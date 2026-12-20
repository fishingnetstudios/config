package io.github.fishingnetstudios.config.configdoc.cli;

import io.github.fishingnetstudios.config.Dictionary;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class ApplicationClasspath {
  private static final String CORE_CLASS =
      CliRequest.STANDARD_PACKAGE.replace('.', '/') + "/ConfigFactory.class";
  private final String corePackage;
  private final String factoryClass;
  private static final String CORE_METADATA =
      "META-INF/maven/io.github.fishingnetstudios.config/config-core/pom.properties";
  private final List<Path> inputs;
  private final Set<Path> entries;

  ApplicationClasspath(CliRequest request, Path base) throws IOException {
    corePackage = request.corePackage;
    factoryClass = corePackage.replace('.', '/') + "/ConfigFactory.class";
    inputs = expand(request.inputs, base);
    entries = new LinkedHashSet<>(inputs);
    entries.addAll(expand(request.dependencies, base));
  }

  URLClassLoader open(String version, PrintStream diagnostics) throws IOException {
    Set<Path> checked = new LinkedHashSet<>();
    for (Path path : entries) checkCore(path, version, diagnostics, checked);
    List<URL> urls = new ArrayList<>();
    for (Path path : entries) urls.add(path.toUri().toURL());
    URL[] classpath = urls.toArray(URL[]::new);
    ClassLoader parent = ConfigDocCli.class.getClassLoader();
    if (corePackage.equals(CliRequest.STANDARD_PACKAGE))
      return new URLClassLoader(classpath, parent);
    return new RelocatedCoreLoader(classpath, parent, corePackage);
  }

  Set<String> discover(List<CliRequest.PackageFilter> filters) throws IOException {
    Set<String> result = new TreeSet<>();
    if (filters.isEmpty()) return result;
    for (Path path : inputs) {
      if (Files.isDirectory(path)) {
        try (Stream<Path> files = Files.walk(path)) {
          files
              .filter(Files::isRegularFile)
              .map(file -> path.relativize(file).toString().replace('\\', '/'))
              .forEach(name -> addClass(name, filters, result));
        }
      } else {
        try (JarFile jar = openJar(path)) {
          jar.versionedStream().forEach(entry -> addClass(entry.getName(), filters, result));
        }
      }
    }
    return result;
  }

  @Override
  public String toString() {
    return inputs.toString();
  }

  private void addClass(String entry, List<CliRequest.PackageFilter> filters, Set<String> result) {
    if (!entry.endsWith(".class")
        || entry.startsWith("META-INF/")
        || entry.endsWith("package-info.class")
        || entry.equals("module-info.class")) return;
    String name = entry.substring(0, entry.length() - ".class".length()).replace('/', '.');
    if (!corePackage.equals(CliRequest.STANDARD_PACKAGE) && name.startsWith(corePackage + "."))
      return;
    if (filters.stream().anyMatch(filter -> filter.matches(name))) result.add(name);
  }

  private static List<Path> expand(List<Object> configured, Path base) throws IOException {
    Set<Path> paths = new LinkedHashSet<>();
    for (Object entry : configured) {
      if (entry instanceof String) {
        paths.add(classpathPath(base.resolve((String) entry)));
        continue;
      }
      Dictionary item = (Dictionary) entry;
      if (item.containsKey("glob")) {
        paths.addAll(expandGlob(base, (String) item.get("glob")));
      } else {
        Path file = base.resolve((String) item.get("classpathFile"));
        String content = Files.readString(file, StandardCharsets.UTF_8).strip();
        if (!content.isEmpty()) {
          for (String part : content.split(Pattern.quote(java.io.File.pathSeparator), -1)) {
            if (part.isBlank())
              throw new IllegalArgumentException("Empty entry in classpath file: " + file);
            paths.add(classpathPath(base.resolve(part)));
          }
        }
      }
    }
    return List.copyOf(paths);
  }

  private static List<Path> expandGlob(Path base, String value) throws IOException {
    String glob = value.replace('\\', '/');
    var wildcard = Pattern.compile("[*?\\[{]").matcher(glob);
    if (!wildcard.find()) return List.of(classpathPath(base.resolve(value)));
    int split = glob.lastIndexOf('/', wildcard.start()) + 1;
    Path directory = base.resolve(glob.substring(0, split)).normalize();
    String pattern = glob.substring(split);
    int maxDepth = pattern.contains("**") ? Integer.MAX_VALUE : pattern.split("/").length;
    PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:" + pattern);
    List<Path> matches;
    try (Stream<Path> candidates = Files.walk(directory, maxDepth)) {
      matches =
          candidates
              .filter(path -> matcher.matches(directory.relativize(path)))
              .sorted()
              .collect(Collectors.toList());
    }
    if (matches.isEmpty())
      throw new IllegalArgumentException("Classpath glob matched nothing: " + value);
    List<Path> paths = new ArrayList<>();
    for (Path path : matches) paths.add(classpathPath(path));
    return paths;
  }

  private static Path classpathPath(Path path) throws IOException {
    if (Files.isDirectory(path)
        || (Files.isRegularFile(path)
            && path.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(".jar"))) {
      return path.toRealPath();
    }
    throw new IllegalArgumentException("Expected a JAR or compiled class directory: " + path);
  }

  private static JarFile openJar(Path path) throws IOException {
    return new JarFile(path.toFile(), false, JarFile.OPEN_READ, Runtime.version());
  }

  private void checkCore(Path path, String version, PrintStream diagnostics, Set<Path> checked)
      throws IOException {
    if (!checked.add(path)) return;
    if (Files.isDirectory(path)) {
      if (Files.isRegularFile(path.resolve(CORE_CLASS))
          || Files.isRegularFile(path.resolve(factoryClass))) {
        Path metadata = path.resolve(CORE_METADATA);
        try (InputStream stream =
            Files.isRegularFile(metadata) ? Files.newInputStream(metadata) : null) {
          compareCore(path, stream, version, diagnostics);
        }
      }
      return;
    }
    try (JarFile jar = openJar(path)) {
      if (jar.getJarEntry(CORE_CLASS) != null || jar.getJarEntry(factoryClass) != null) {
        var metadata = jar.getJarEntry(CORE_METADATA);
        try (InputStream stream = metadata == null ? null : jar.getInputStream(metadata)) {
          compareCore(path, stream, version, diagnostics);
        }
      }
      Manifest manifest = jar.getManifest();
      String extra = manifest == null ? null : manifest.getMainAttributes().getValue("Class-Path");
      if (extra == null || extra.isBlank()) return;
      for (String item : extra.strip().split("\\s+")) {
        URI resolved = path.toUri().resolve(item);
        if (!"file".equalsIgnoreCase(resolved.getScheme())) {
          throw new IllegalArgumentException(
              "Nonlocal manifest Class-Path entry in " + path + ": " + item);
        }
        Path dependency = Path.of(resolved);
        if (Files.exists(dependency))
          checkCore(dependency.toRealPath(), version, diagnostics, checked);
      }
    }
  }

  private static void compareCore(
      Path artifact, InputStream metadata, String version, PrintStream diagnostics)
      throws IOException {
    Properties properties = new Properties();
    if (metadata != null) properties.load(metadata);
    String actual = properties.getProperty("version");
    if (actual == null || actual.isBlank()) {
      diagnostics.println("Warning: cannot determine config-core version in " + artifact);
    } else if (!version.equals(actual)) {
      diagnostics.println(
          "Warning: config-core version mismatch in "
              + artifact
              + ": found "
              + actual
              + ", CLI bundles "
              + version);
    }
  }
}
