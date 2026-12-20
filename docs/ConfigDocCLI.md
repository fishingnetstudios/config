# ConfigDoc CLI

Download the standalone JAR or the Unix archive from [GitHub Releases](https://github.com/fishingnetstudios/config/releases). Both require Java on your PATH. Use a Java runtime that can load your application's compiled classes. Your application can depend on `config-core` alone.

On Linux or macOS, extract the archive into its own directory and keep the launcher beside `configdoc.jar`.

```sh
mkdir -p tools
tar -xzf configdoc-2.0.0-beta.3.tar.gz -C tools
./tools/configdoc --config configdoc.config.json
```

On any platform, run the downloaded JAR with `java -jar config-configdoc-cli-2.0.0-beta.3.jar --version`. To build from source, run `mvn -pl config-configdoc-cli -am package` and use the JAR under `target`.

```sh
java -jar config-configdoc-cli/target/config-configdoc-cli-2.0.0-beta.3.jar --config configdoc.config.json
```

Use `--config -` to read a UTF-8 request from stdin. The CLI also supports `--help` and `--version`.

```json
{
  "configVersion": "1.0",
  "classpath": {
    "inputs": ["target/classes", {"glob": "modules/*.jar"}],
    "dependencies": [{"classpathFile": "target/classpath.txt"}]
  },
  "factory": {"class": "com.example.ConfigSetup", "method": "createFactory"},
  "discovery": {
    "roots": ["com.example.ServerConfig"],
    "packages": [
      {
        "name": "com.example.storage",
        "recursive": true,
        "include": ["**/*Config"],
        "exclude": ["internal/**"]
      }
    ],
    "onError": "fail"
  },
  "output": {"file": "build/configdoc.json", "pretty": true}
}
```

## Classpath

Both lists accept ordinary JAR paths, compiled class directories, and structured entries with either `glob` or `classpathFile`. A classpath file contains paths separated by the current platform's classpath separator. Relative paths, including paths within a classpath file, resolve from the request file's parent or the working directory when reading stdin. Glob matches are sorted before adding them to the classpath. Package discovery scans only `inputs`. Dependencies remain available to the class loader and can be named as explicit roots.

Maven users can run `mvn compile dependency:build-classpath -Dmdep.outputFile=target/classpath.txt`. Gradle users can supply the source set's compiled class directories as inputs and its resolved runtime dependencies as dependency paths. Supply ordinary JARs or directories so Java can load them directly.

### Relocated applications

**`classpath.corePackage` applies to the entire request.** The CLI creates one child class loader for all inputs and dependencies. It reads the package name from the request, defaulting to `io.github.fishingnetstudios.config`. Input order has no effect on this choice.

If your build shades `config-core`, set `corePackage` to the full package containing the relocated `ConfigFactory`. In this example, `plugin.jar` contains `com/example/plugin/libs/config/ConfigFactory.class`, and `settings.jar` references annotations in that package.

```json
{
  "configVersion": "1.0",
  "classpath": {
    "inputs": ["plugin.jar", "settings.jar"],
    "corePackage": "com.example.plugin.libs.config"
  },
  "discovery": {"roots": ["com.example.plugin.Settings"]}
}
```

The loader maps references from either JAR and from dependencies to the CLI's bundled core classes in memory. This lets the scanner recognize annotations and share the same `ConfigFactory` type with the application. Use the application's actual binary names for roots and factory owners. Package scanning skips the relocated library package.

Inputs using the standard package can share a request with inputs using one relocated package. If two applications relocate core to different packages, such as `a.libs.config` and `b.libs.config`, run separate requests with each application's own inputs, dependencies, and `corePackage`. Each request supports one relocation prefix.

This mapping covers Java type references, including annotations and method signatures. For code that looks up relocated class names through strings or relies on relocated resources, use the compiled classes before shading.

### How the core version check works

The CLI bundles the same `config-core` release as its Maven project version. Run `java -jar config-configdoc-cli-2.0.0-beta.3.jar --version` to see that release. Before resolving the application factory, the CLI checks JARs and class directories from both classpath lists, including local JAR manifest classpath entries.

1. Look for `ConfigFactory.class` under the standard package or the configured relocation package.
2. In each matching artifact, read `version` from `META-INF/maven/io.github.fishingnetstudios.config/config-core/pom.properties`. These are the original Maven coordinates even after package relocation.
3. Compare the full version string, including any qualifier. If the application uses `2.0.0-beta.2` and the CLI bundles `2.0.0-beta.3`, the CLI warns on stderr with the artifact path and both versions, then continues using its bundled core. Incompatible APIs can still cause class loading or export to fail.

If a matching artifact lacks the properties file or a nonblank version, the CLI warns on stderr and continues. Preserve the properties file during shading to enable the check. The CLI uses the bundled core when the classpath supplies no core copy. A relocation outside both checked packages goes undetected, so a missing warning alone cannot confirm compatibility.

## Factory and discovery

Omit `factory` to use the default `ConfigFactory`. To reuse application settings, provide `class` and exactly one of `field` or `method`. The member must be static and provide a `ConfigFactory` or `Supplier<ConfigFactory>`. Methods take zero arguments. The CLI invokes a supplier once per export. The CLI loads application classes without invoking their entry point. Accessing the selected factory and inspecting some types, such as enums, can initialize classes and execute application code.

Use binary class names for explicit roots, including `Outer$Nested` for nested classes. Package filters match package-relative binary names, using `/` as the folder separator and omitting the `.class` extension. A package string scans recursively. Structured filters can disable recursion and use `*`, `?`, and `**` in include and exclude patterns. Filters apply to their own package selection. Scanning considers concrete classes, abstract classes, and static nested classes. Explicit roots are processed first and deduplicated.

Discovery defaults to `"fail"`. Set `onError` to `"skip"` to warn and skip an automatically discovered root that fails to load or scan. Explicit root failures, factory failures, unsupported request versions, broken links in retained schemas, and zero resolved roots cause a failed export.

## Missing runtime dependencies

Supply the JARs or class directories needed to load the selected roots and resolve their schemas in `classpath.dependencies`. A missing field type can surface as `NoClassDefFoundError`, while a missing generic argument can surface as `TypeNotPresentException`. A missing superclass can prevent the root from loading.

Set `"classpath": {"allowMissingTypes": true}` to enable recovery for missing class references found in field descriptors and generic field signatures. For example, if `ServerConfig` declares `Map<Location, Warehouse>` and `Location` is absent, the CLI warns on stderr, preserves the map and the unresolved binary name, and continues scanning the available `Warehouse` branch. It supplies temporary placeholder classes to reflection using the ASM library bundled in the CLI.

Recovery is off by default. With recovery enabled, supply real dependencies for missing superclasses, interfaces used in the class hierarchy, annotations, and types needed by running factory or processor code. A placeholder represents a field type's name and observed generic arity. It carries no methods, application behavior, enum constants, or inheritance metadata from the missing dependency. A configuration that relies on those details can still fail to scan or export.

| Where an unrecovered failure occurs | CLI behavior |
| --- | --- |
| Loading or scanning an explicit root | The export fails. |
| Loading or scanning an automatically discovered root | The export fails by default. With `discovery.onError` set to `"skip"`, the CLI warns and skips the entire root. At least one root must still resolve. |
| Resolving a nested schema during model generation | The export fails even with `discovery.onError` set to `"skip"`. |

The CLI reports failed exports on stderr and exits with status `1`. See the [unresolved type representation](ConfigDoc.md#missing-runtime-types).

## Output and versions

The default is compact UTF-8 JSON on stdout. Use `output.file` to write directly to a file and `output.pretty` to indent the output. A failed model export preserves an existing destination when using `output.file`. Diagnostics and application console output go to stderr. The CLI returns a nonzero status on failure.

The required `configVersion` is independent of the Maven release and the exported model's `formatVersion`. A CLI accepts its current request version and earlier minor versions under the same major version. This release supports request version `1.0`, including `classpath.corePackage`, and produces [ConfigDoc JSON v1.0](ConfigDoc.md).
