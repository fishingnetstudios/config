# Config project skills

- **Object mapping and schemas.** Work in `config-core` for schemas, dictionaries, adapters, validation, and object conversion. Start with `ConfigFactory`, `ConfigNormalizer`, or `ConfigDenormalizer`. The conversion layer maps Java objects to and from the format-neutral `Dictionary`. Use the relevant section of [Internal.md](docs/Internal.md) for changes to property resolution, type adaptation, or polymorphism.
- **JSON parsing and writing.** Work in `config-json` for JSON syntax and encoding. Use `JsonParserTest` and `JsonWriterTest` for focused behavior and `JsonTestSuiteTest` for conformance. If the conformance fixtures are missing, run `git submodule update --init -- config-json/src/test/resources/JSONTestSuite`.
- **Configuration documentation JSON.** Work in `config-configdoc`. Start at `ConfigDocBuilder` for the Java entry point and `ConfigDocGenerator` for the exported model. See [ConfigDoc.md](docs/ConfigDoc.md) for the output contract.
- **ConfigDoc CLI.** Work in `config-configdoc-cli`. Start at `ConfigDocCli` for the executable entry point and `CliRequest` for request parsing and validation. See [ConfigDocCLI.md](docs/ConfigDocCLI.md) for the request contract.

## Core conversion regressions

- **Adapter lookup.** Keep resolved lookups separate from the index used for hierarchy traversal. A cached hit or miss must leave the adapter selected for other classes unchanged. In `CacheableAdapterProviderTest`, compare a fresh provider with one that has already looked up a related type.
- **Numeric conversion.** Parse integer strings for `long` directly before using the lenient floating-point fallback. Test values above `2^53` and near the `long` limits alongside existing fractional-string and strict-mode behavior in `LongAdapterTest`.
- **Deep cloning.** Check `Object.class` targets when changing denormalization of simple values. With `DEEP_CLONE` enabled, verify that nested mutable values have independent identities. See `ConfigDenormalizerTest`.
- **Factory builder reuse.** Snapshot normalizer settings, denormalizer settings, and registered instance assemblers when building each factory. In `ConfigFactoryTest`, build before and after changing the same builder and check both factories.

## Maven release version

- Update the root version and the four reactor modules' parent versions together. The standalone example uses its own project version to resolve Config artifacts. The benchmark pins those artifacts through `config.version`.
- Update release coordinates and versioned CLI commands in [README.md](README.md) and [ConfigDocCLI.md](docs/ConfigDocCLI.md). Check the JSON contract rules below separately when changing request or output formats.

## ConfigDoc JSON versioning

The CLI request's `configVersion` and the exported model's `formatVersion` are independent `major.minor` strings. Both start at `1.0` and evolve independently of the Maven release and the bundled `config-core` version.

- Use the last published contract as the compatibility baseline. Changes made while preparing the initial `1.0` can stay in `1.0`. Once a format is published, increment its minor version for compatible changes and its major version for breaking changes. Changes that preserve the JSON contract need no format bump.
- **CLI requests.** A CLI accepts its current and earlier minor versions within its supported major version. Preserve the meaning and defaults of older requests. Adding an optional key such as `classpath.corePackage` after release is a minor change when older requests keep their behavior. Changing the default behavior for an existing request is a breaking change. Reject missing, malformed, or unsupported versions before loading application classes.
- **Exported model.** A reader accepts supported major versions and ignores unknown optional fields within them, including fields added by a newer minor version. Adding an optional output field is a minor change. Removing or renaming an existing field, or changing its type or meaning incompatibly, requires a major version.
- When a format version changes, update its version in code, the corresponding guide and examples, and the relevant tests. For CLI requests, verify that older supported requests still work and unsupported versions are rejected. For the exported model, check the emitted version and any affected model fixtures.

## Verification

- Use JDK 21 to match the [Maven CI workflow](.github/workflows/maven.yml) and keep production code compatible with the Java 11 target in [pom.xml](pom.xml).
- From the repository root, run `mvn -pl config-json -am test` for JSON changes, substituting the relevant module for other changes. Run `mvn test` for cross-module changes. The root reactor builds `config-core`, `config-json`, `config-configdoc`, and `config-configdoc-cli`. The `example` and `benchmark` projects have separate POMs.
- Maven runs Spotless with Google Java Format before tests. If formatting needs correction, scope `mvn spotless:apply` to the affected module.
- When committing independent fixes, include each fix and its regression test in the same commit. Check formatting and run the affected tests before committing. Use the message format in [CONTRIBUTING.md](CONTRIBUTING.md).
