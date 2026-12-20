# ConfigDoc JSON v1.0

ConfigDoc exports the schemas your Java program scans at runtime. A Node.js build, a browser preview, or another consumer can read the resulting UTF-8 JSON without the original sources, classpath, or JVM.

## Export a document

Add `io.github.fishingnetstudios.config:config-configdoc` to your Java project. Compile and run an exporter with your configuration classes on its classpath. Use the same `ConfigFactory` that configures naming, scanning, adapters, and registered shapes.

```java
ConfigFactory factory = ConfigFactory.create().build();
factory.getShapeRegistry().register(Weapon.class);

new ConfigDocBuilder(factory)
    .withSchema(factory.getSchema(GameConfig.class))
    .generate(new File("build/configdoc.json"));
```

Pass the resulting file to your documentation build or preview. The argument to `generate(File)` is a file path. `generate(Writer)` writes compact JSON. Use `generate(writer, true)` for pretty-printed JSON. Both writer overloads leave the writer open. Output errors propagate as `IOException`. A builder instance is mutable and is not thread-safe.

The factory lets the exporter discover class schemas below the roots. Explicit roots supply additional candidate schemas. Use `withBindingResolver` to select a particular schema for an ambiguous property or type position. The callback receives the owning class schema, effective property, type path, and raw Java class. Return a schema for that class, or return `null` to use the default lookup. Exports fail on ambiguity with the property, path, and candidate roots in the error.

Dictionary properties provide their nested schemas directly. The no-argument builder supports dictionary exports and references to explicitly supplied class schemas. Use the scanning factory for full class discovery and all exports involving discriminators. Custom shape registries must expose their resolved mappings through `ShapeRegistry.mappings`.

## Document structure

| Field | Contents |
| --- | --- |
| `formatVersion` | Format version string, initially `"1.0"` |
| `roots` | IDs of explicitly supplied schemas in input order |
| `schemas` | Class and dictionary schema definitions by ID |
| `types` | Java type definitions by ID |
| `validations` | Validation definitions by ID |

IDs are opaque and local to one document. Resolve each ID in its own registry. Graphs may contain cycles, so track visited IDs when traversing recursively. A reader should reject unsupported major versions and ignore unknown optional fields in a supported major version. Minor versions permit compatible additions. The format version is independent of the Java library version.

### Schemas and properties

Each schema has `kind` (`class` or `dictionary`) and one ordered `properties` array. Class schemas also carry a Java `type` ID.

The properties are the scanner's effective results. A property inherited into a schema appears directly in that schema's array. Each property has `name`, `aliases`, `description`, `type`, and `validations`. Descriptions are ordered raw lines with blank lines and whitespace preserved. An unspecified dictionary property type is represented by `java.lang.Object`.

Class properties also have `fieldName` and the boolean flags `optional`, `constant`, `transient`, `fallback`, and `discriminator`. Optional `normalizer` and `denormalizer` objects contain the processor's `strategy`.

### Contextual bindings

A property may have a `bindings` array. Each entry holds a `path` through that property's Java type and a target `schema` ID. Begin at the property's `type`. An integer selects a zero-based generic argument. The string `"component"` selects an array component.

| Java type | Path to the `Warehouse` schema |
| --- | --- |
| `Warehouse` | `[]` |
| `List<Warehouse>` | `[0]` |
| `Map<String, List<Warehouse>>` | `[1, 0]` |
| `Warehouse[]` | `["component"]` |

For example, `{"path":[1,0],"schema":"s2"}` applies `s2` to a map value's list elements. Each property can choose its own target for the same Java type.

### Java types

Consumers can use binary class names and type arguments to link to Javadoc or to other types in the document.

| `kind` | Fields |
| --- | --- |
| `class`, `primitive` | `name` |
| `enum` | `name`, ordered `constants` entries with `name` and optional serialized `value` |
| `array` | `component` type ID |
| `parameterized` | `raw` type ID, ordered `arguments`, optional `owner` type ID |
| `wildcard` | `upperBounds` and `lowerBounds` type ID arrays |
| `variable` | `name`, `declaration`, and `bounds` type IDs |

A type variable's `declaration` contains its declaring class `type` ID and a `kind` of `class`, `method`, or `constructor`. Method and constructor declarations carry erased `parameters` type IDs. Method declarations also carry `name` and an erased `returnType` ID. Recursive bounds refer back to the existing type ID.

The exporter supplies enum values when it can confirm the built-in enum adapter is active. It omits values when custom adapter semantics are unknown.

### Missing runtime types

When a caller supplies placeholder classes through its own class loader, it can pass `withUnresolvedTypePredicate(Predicate<Class<?>>)` to identify those classes by identity. The predicate defaults to treating every class as resolved. Recovery must happen before the factory scans a class whose fields use the missing type. The CLI can provide those placeholders through its [missing dependency option](ConfigDocCLI.md#missing-runtime-dependencies).

An unavailable class is stored as a `class` entry with its binary name and `"unresolved": true`. For example, a property of type `Map<Location, Warehouse>` still references both argument types when `Location` is unavailable. The unresolved position has no schema binding, and the available `Warehouse` position can still link to its schema. Contextual binding callbacks are bypassed for unresolved classes. Unresolved classes cannot be roots, and shape mappings targeting them are omitted.

### Validations and shapes

Each validation definition contains a Java `type` ID and its `message`. A property's `validations` array preserves the order of its checks. The same validation instance can be referenced by multiple properties.

A class with effective discriminators includes `shapes`, in discriminator resolution order. Each entry has the effective configuration `property` name, the registered string `value`, and the target `schema` ID. For example, `{"property":"type","value":"weapon","schema":"s3"}` selects `s3` for the registered value `weapon`. Shape targets can be reachable without being roots.

The format excludes declared-property lists, parent references, defaults, validation expressions and arguments, Java reflection modifiers, and schema display names. Documentation consumers choose the presentation, URLs, and Javadoc base URLs.
