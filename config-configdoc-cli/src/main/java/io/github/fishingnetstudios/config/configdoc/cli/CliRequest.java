package io.github.fishingnetstudios.config.configdoc.cli;

import io.github.fishingnetstudios.config.Dictionary;
import io.github.fishingnetstudios.config.json.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

final class CliRequest {
  static final String VERSION = "1.0";
  static final String STANDARD_PACKAGE = "io.github.fishingnetstudios.config";
  final String corePackage;
  final boolean allowMissingTypes;
  final List<Object> inputs;
  final List<Object> dependencies;
  final List<String> roots;
  final List<PackageFilter> packages;
  final Factory factory;
  final boolean skipErrors;
  final String output;
  final boolean pretty;

  static CliRequest read(Reader reader) throws IOException {
    Dictionary request = object(new JsonParser(reader).parse(), "config");
    String version = string(request.get("configVersion"), "configVersion");
    if (!version.matches("(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)")) {
      throw new IllegalArgumentException("Invalid configVersion: " + version);
    }
    String[] requested = version.split("\\.");
    String[] supported = VERSION.split("\\.");
    if (!supported[0].equals(requested[0])
        || new BigInteger(requested[1]).compareTo(new BigInteger(supported[1])) > 0) {
      throw new IllegalArgumentException(
          "Unsupported configVersion " + version + " (supported: " + VERSION + ")");
    }
    return new CliRequest(request);
  }

  private CliRequest(Dictionary request) {
    keys(request, "config", "configVersion", "classpath", "discovery", "factory", "output");
    Dictionary classpath = section(request, "classpath");
    keys(classpath, "classpath", "inputs", "dependencies", "corePackage", "allowMissingTypes");
    corePackage = text(classpath, "corePackage", "classpath.corePackage", STANDARD_PACKAGE);
    validatePackage(corePackage);
    allowMissingTypes = flag(classpath, "allowMissingTypes", "classpath.allowMissingTypes", false);
    inputs = entries(classpath, "inputs");
    dependencies = entries(classpath, "dependencies");

    Dictionary discovery = section(request, "discovery");
    keys(discovery, "discovery", "roots", "packages", "onError");
    roots = strings(discovery, "roots", "discovery.roots");
    packages = new ArrayList<>();
    for (Object item : array(discovery, "packages", "discovery.packages")) {
      packages.add(new PackageFilter(item));
    }
    String onError = text(discovery, "onError", "discovery.onError", "fail");
    if (!Set.of("fail", "skip").contains(onError)) {
      throw new IllegalArgumentException("Expected fail or skip at discovery.onError");
    }
    skipErrors = onError.equals("skip");
    factory = request.containsKey("factory") ? new Factory(section(request, "factory")) : null;

    Dictionary destination = section(request, "output");
    keys(destination, "output", "file", "pretty");
    output = text(destination, "file", "output.file", null);
    pretty = flag(destination, "pretty", "output.pretty", false);
  }

  private static List<Object> entries(Dictionary cp, String key) {
    String path = "classpath." + key;
    List<Object> entries = array(cp, key, path);
    for (Object entry : entries) {
      if (entry instanceof String) {
        string(entry, path);
      } else {
        Dictionary item = object(entry, path);
        keys(item, path, "glob", "classpathFile");
        if (item.size() != 1) {
          throw new IllegalArgumentException("Expected one glob or classpathFile at " + path);
        }
        string(item.values().iterator().next(), path);
      }
    }
    return entries;
  }

  private static Dictionary section(Dictionary parent, String key) {
    return parent.containsKey(key)
        ? object(parent.get(key), key)
        : new io.github.fishingnetstudios.config.SchemalessDictionary();
  }

  private static Dictionary object(Object value, String path) {
    if (value instanceof Dictionary) return (Dictionary) value;
    throw new IllegalArgumentException("Expected an object at " + path);
  }

  private static void keys(Dictionary dict, String path, String... names) {
    Set<String> allowed = Set.of(names);
    for (String key : dict.keySet()) {
      if (!allowed.contains(key))
        throw new IllegalArgumentException("Unknown setting " + path + "." + key);
    }
  }

  private static String string(Object value, String path) {
    if (value instanceof String && !((String) value).isBlank()) return (String) value;
    throw new IllegalArgumentException("Expected a nonblank string at " + path);
  }

  private static String text(Dictionary dict, String key, String path, String fallback) {
    return dict.containsKey(key) ? string(dict.get(key), path) : fallback;
  }

  private static boolean flag(Dictionary dict, String key, String path, boolean fallback) {
    if (!dict.containsKey(key)) return fallback;
    Object value = dict.get(key);
    if (value instanceof Boolean) return (Boolean) value;
    throw new IllegalArgumentException("Expected a boolean at " + path);
  }

  private static List<Object> array(Dictionary dict, String key, String path) {
    if (!dict.containsKey(key)) return List.of();
    Object value = dict.get(key);
    if (value instanceof Object[]) return Arrays.asList((Object[]) value);
    throw new IllegalArgumentException("Expected an array at " + path);
  }

  private static List<String> strings(Dictionary dict, String key, String path) {
    List<String> values = new ArrayList<>();
    for (Object item : array(dict, key, path)) values.add(string(item, path));
    return values;
  }

  static final class Factory {
    final String owner;
    final String member;
    final boolean method;

    Factory(Dictionary factory) {
      keys(factory, "factory", "class", "field", "method");
      owner = string(factory.get("class"), "factory.class");
      method = factory.containsKey("method");
      if (method == factory.containsKey("field")) {
        throw new IllegalArgumentException(
            "Specify exactly one of factory.field and factory.method");
      }
      member = string(factory.get(method ? "method" : "field"), "factory member");
    }
  }

  private static void validatePackage(String name) {
    for (String part : name.split("\\.", -1)) {
      if (!part.matches("\\p{javaJavaIdentifierStart}\\p{javaJavaIdentifierPart}*")) {
        throw new IllegalArgumentException("Invalid package name: " + name);
      }
    }
  }

  static final class PackageFilter {
    final String name;
    final boolean recursive;
    final List<Pattern> include;
    final List<Pattern> exclude;

    PackageFilter(Object item) {
      if (item instanceof String) {
        name = string(item, "discovery.packages");
        recursive = true;
        include = List.of();
        exclude = List.of();
      } else {
        Dictionary filter = object(item, "discovery.packages");
        keys(filter, "discovery.packages", "name", "recursive", "include", "exclude");
        name = string(filter.get("name"), "discovery.packages.name");
        recursive = flag(filter, "recursive", "discovery.packages.recursive", true);
        include = patterns(strings(filter, "include", "discovery.packages.include"));
        exclude = patterns(strings(filter, "exclude", "discovery.packages.exclude"));
      }
      validatePackage(name);
    }

    boolean matches(String className) {
      String prefix = name + ".";
      if (!className.startsWith(prefix)) return false;
      String relative = className.substring(prefix.length()).replace('.', '/');
      return (recursive || !relative.contains("/"))
          && (include.isEmpty() || include.stream().anyMatch(p -> p.matcher(relative).matches()))
          && exclude.stream().noneMatch(p -> p.matcher(relative).matches());
    }

    @Override
    public String toString() {
      return name + " (recursive=" + recursive + ")";
    }

    private static List<Pattern> patterns(List<String> globs) {
      List<Pattern> result = new ArrayList<>();
      for (String glob : globs) {
        StringBuilder regex = new StringBuilder();
        for (int i = 0; i < glob.length(); i++) {
          char ch = glob.charAt(i);
          if (ch == '*' && glob.startsWith("**/", i)) {
            regex.append("(?:.*/)?");
            i += 2;
          } else if (ch == '*' && glob.startsWith("**", i)) {
            regex.append(".*");
            i++;
          } else if (ch == '*') {
            regex.append("[^/]*");
          } else if (ch == '?') {
            regex.append("[^/]");
          } else {
            regex.append(Pattern.quote(String.valueOf(ch)));
          }
        }
        result.add(Pattern.compile(regex.toString()));
      }
      return result;
    }
  }
}
