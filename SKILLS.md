# Config project skills

- **Object mapping and schemas.** Work in `config-core` for schemas, dictionaries, adapters, validation, and object conversion. Start with `ConfigFactory`, `ConfigNormalizer`, or `ConfigDenormalizer`. The conversion layer maps Java objects to and from the format-neutral `Dictionary`. Use the relevant section of [Internal.md](docs/Internal.md) for changes to property resolution, type adaptation, or polymorphism.
- **JSON parsing and writing.** Work in `config-json` for JSON syntax and encoding. Use `JsonParserTest` and `JsonWriterTest` for focused behavior and `JsonTestSuiteTest` for conformance. If the conformance fixtures are missing, run `git submodule update --init -- config-json/src/test/resources/JSONTestSuite`.
- **Generated configuration docs.** Work in `config-configdoc`. Start at `ConfigDocBuilder` for the Java entry point and `src/main/resources` within that module for the generated site's templates and assets.

## Verification

- Use JDK 17 as in CI and keep production code compatible with the Java 11 target in [pom.xml](pom.xml).
- From the repository root, run `mvn -pl config-json -am test` for JSON changes, substituting the relevant module for other changes. Run `mvn test` for cross-module changes. The root reactor builds `config-core`, `config-json`, and `config-configdoc`. The `example` and `benchmark` projects have separate POMs.
- Maven runs Spotless with Google Java Format before tests. If formatting needs correction, scope `mvn spotless:apply` to the affected module.
