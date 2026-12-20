package io.github.fishingnetstudios.config.configdoc;

import io.github.fishingnetstudios.config.ConfigFactory;
import io.github.fishingnetstudios.config.Dictionary;
import io.github.fishingnetstudios.config.blueprint.ClassProperty;
import io.github.fishingnetstudios.config.blueprint.ClassSchema;
import io.github.fishingnetstudios.config.blueprint.Schema;
import io.github.fishingnetstudios.config.configdoc.internal.ConfigDocGenerator;
import io.github.fishingnetstudios.config.json.JsonWriter;
import io.github.fishingnetstudios.config.json.JsonWriterOptions;
import java.io.File;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Builds a ConfigDoc JSON document from scanned configuration schemas.
 *
 * <p>This builder is mutable and is not thread-safe.
 */
public class ConfigDocBuilder {
  private final List<Schema<?>> roots = new ArrayList<>();
  private final ConfigFactory factory;
  private Predicate<Class<?>> unresolvedTypePredicate = type -> false;
  private SchemaBindingResolver bindingResolver = (owner, property, path, type) -> null;

  /**
   * Selects a class schema for a particular use of a Java type.
   *
   * <p>The default lookup is sufficient when a Java type has one applicable schema. Use a
   * resolver when the same type has multiple schemas and the correct choice depends on the
   * property or its type position. For example, two factories might expose different
   * configuration keys for {@code Warehouse} because they use different naming policies.</p>
   *
   * <p>In the example below, {@code GameConfig.warehouses} is a {@code List<Warehouse>} whose
   * elements use keys from {@code warehouseFactory}. The resolver links the list elements to
   * that factory's scanned schema, so consumers see the keys used in that part of the
   * configuration. Other type positions use the default lookup.</p>
   *
   * <p>A resolver makes this choice explicit, but the caller must keep it in sync with the
   * model. For example, changing a property's configuration key or moving its element type
   * to a different generic argument may require updating the resolver.</p>
   *
   * <pre>{@code
   * ClassSchema warehouseSchema = warehouseFactory.getSchema(Warehouse.class);
   * ConfigDocBuilder builder =
   *     new ConfigDocBuilder(factory)
   *         .withSchema(factory.getSchema(GameConfig.class))
   *         .withBindingResolver((owner, property, path, type) -> {
   *           if (owner.type() == GameConfig.class
   *               && property.name().equals("warehouses")
   *               && path.equals(List.of(0))
   *               && type == Warehouse.class) {
   *             return warehouseSchema;
   *           }
   *           return null;
   *         });
   * builder.generate(new File("configdoc.json"));
   * }</pre>
   */
  @FunctionalInterface
  public interface SchemaBindingResolver {
    /**
     * Resolves the schema for a class property or a nested position within its Java type.
     *
     * @param owner the schema exposing the effective property
     * @param property the effective property being exported
     * @param path an immutable path from the property's type. An empty path selects the type
     *     itself, a zero-based integer selects a generic argument, and {@code "component"}
     *     selects an array component.
     * @param type the Java class at that position, using the raw class for a parameterized type
     * @return a schema whose {@link ClassSchema#type()} matches {@code type}, or {@code null} to
     *     use the default lookup
     */
    ClassSchema resolve(
        ClassSchema owner, ClassProperty property, List<Object> path, Class<?> type);
  }

  /**
   * Sets the callback used to select contextual class schema bindings during export.
   *
   * @param resolver the resolver to use before the default lookup
   * @return this builder
   */
  public ConfigDocBuilder withBindingResolver(SchemaBindingResolver resolver) {
    this.bindingResolver = Objects.requireNonNull(resolver);
    return this;
  }

  /**
   * Creates an exporter for dictionary schemas and class schemas whose relationships can be
   * resolved from the supplied roots or a {@link SchemaBindingResolver}. Use
   * {@link #ConfigDocBuilder(ConfigFactory)} when exporting schemas with discriminators.
   */
  public ConfigDocBuilder() {
    this.factory = null;
  }

  /**
   * Creates an exporter that can discover nested class schemas, registered shapes, and enum adapters.
   *
   * @param factory the factory used to scan the configuration model
   */
  public ConfigDocBuilder(ConfigFactory factory) {
    this.factory = Objects.requireNonNull(factory);
  }

  /**
   * Identifies placeholder classes supplied by the caller's class loader. ConfigDoc records
   * their binary names and omits schema traversal at those types.
   *
   * @param predicate a stable test for placeholder class identities during an export
   * @return this builder
   */
  public ConfigDocBuilder withUnresolvedTypePredicate(Predicate<Class<?>> predicate) {
    unresolvedTypePredicate = Objects.requireNonNull(predicate);
    return this;
  }

  /**
   * Adds a schema to the document's roots.
   *
   * @param schema the scanned class or dictionary schema
   * @return this builder
   */
  public ConfigDocBuilder withSchema(Schema<?> schema) {
    roots.add(Objects.requireNonNull(schema));
    return this;
  }

  /**
   * Writes a pretty-printed UTF-8 JSON document, creating parent directories as needed.
   *
   * @param output the destination file
   * @return this builder
   * @throws IOException if the destination cannot be written
   */
  public ConfigDocBuilder generate(File output) throws IOException {
    var model =
        new ConfigDocGenerator(factory, roots, bindingResolver, unresolvedTypePredicate).build();
    Path path = output.toPath().toAbsolutePath();
    Files.createDirectories(path.getParent());
    Path temporary = Files.createTempFile(path.getParent(), ".configdoc-", ".json");
    try {
      try (Writer writer = Files.newBufferedWriter(temporary)) {
        writeModel(writer, model, true);
      }
      try {
        Files.move(
            temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
      } catch (AtomicMoveNotSupportedException ignored) {
        Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
      }
    } finally {
      Files.deleteIfExists(temporary);
    }
    return this;
  }

  /**
   * Writes a compact JSON document. The caller manages the writer's lifecycle.
   *
   * @param output the writer that receives the document
   * @return this builder
   * @throws IOException if writing fails
   */
  public ConfigDocBuilder generate(Writer output) throws IOException {
    return generate(output, false);
  }

  /**
   * Writes a JSON document with the requested formatting. The caller manages the writer's
   * lifecycle.
   *
   * @param output the writer that receives the document
   * @param pretty whether to indent the document and end it with a newline
   * @return this builder
   * @throws IOException if writing fails
   */
  public ConfigDocBuilder generate(Writer output, boolean pretty) throws IOException {
    writeModel(
        output,
        new ConfigDocGenerator(factory, roots, bindingResolver, unresolvedTypePredicate).build(),
        pretty);
    return this;
  }

  /**
   * Serializes an already resolved model.
   *
   * @param writer the destination writer
   * @param model the document to serialize
   * @param pretty whether to add indentation and a trailing newline
   * @throws IOException if writing fails
   */
  private static void writeModel(Writer writer, Dictionary model, boolean pretty)
      throws IOException {
    new JsonWriter(writer, JsonWriterOptions.create().setPretty(pretty).build()).serialize(model);
    if (pretty) writer.write('\n');
  }
}
