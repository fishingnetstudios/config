package io.github.fishingnetstudios.config.configdoc;

import static org.junit.jupiter.api.Assertions.*;

import io.github.fishingnetstudios.config.ConfigFactory;
import io.github.fishingnetstudios.config.Dictionary;
import io.github.fishingnetstudios.config.json.JsonParser;
import io.github.fishingnetstudios.config.meta.Discriminator;
import io.github.fishingnetstudios.config.meta.Shape;
import io.github.fishingnetstudios.config.meta.Validate;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ConfigDocBuilderTest {
  static class Root {
    Map<String, List<Base[]>> targets;
  }

  static class Base {
    @Discriminator String kind;

    @Validate("not-null")
    protected String inherited;

    private String hidden;
    Base next;
  }

  @Shape(discriminator = "kind", value = "child")
  static class Child extends Base {
    int score;
  }

  @Test
  void writerSupportsPrettyAndCompactOutput() throws IOException {
    ConfigDocBuilder builder = new ConfigDocBuilder();
    StringWriter defaults = new StringWriter();
    StringWriter pretty = new StringWriter();
    StringWriter compact = new StringWriter();

    assertSame(builder, builder.generate(defaults));
    assertSame(builder, builder.generate(pretty, true));
    assertSame(builder, builder.generate(compact, false));
    assertEquals(defaults.toString(), compact.toString());
    assertTrue(pretty.toString().contains("\n  \"formatVersion\": \"1.0\""));
    assertFalse(compact.toString().contains("\n"));
    Dictionary model = (Dictionary) new JsonParser(new StringReader(compact.toString())).parse();
    assertEquals("1.0", model.get("formatVersion"));
  }

  @Test
  void exportsNestedBindingsAndRegisteredShapesFromEffectiveSchemas() throws IOException {
    ConfigFactory factory = ConfigFactory.create().build();
    factory.getShapeRegistry().register(Child.class);

    Dictionary model =
        export(new ConfigDocBuilder(factory).withSchema(factory.getSchema(Root.class)));
    assertEquals("1.0", model.get("formatVersion"));
    Object[] roots = (Object[]) model.get("roots");
    assertEquals(1, roots.length);
    Dictionary schemas = (Dictionary) model.get("schemas");
    Dictionary root = (Dictionary) schemas.get(roots[0]);
    Dictionary binding = first(property(root, "targets"), "bindings");
    assertArrayEquals(
        new Object[] {"1", "0", "component"},
        Arrays.stream((Object[]) binding.get("path")).map(Object::toString).toArray());
    Dictionary base = (Dictionary) schemas.get(binding.get("schema"));
    assertEquals(binding.get("schema"), first(property(base, "next"), "bindings").get("schema"));

    Dictionary shape = first(base, "shapes");
    assertEquals("kind", shape.get("property"));
    assertEquals("child", shape.get("value"));
    Dictionary child = (Dictionary) schemas.get(shape.get("schema"));
    assertFalse(child.containsKey("parent"));
    assertFalse(child.containsKey("effectiveProperties"));
    assertNotNull(property(child, "score"));
    assertNotNull(property(child, "inherited"));
    assertNull(property(child, "hidden"));
    Object validation = ((Object[]) property(child, "inherited").get("validations"))[0];
    assertNotNull(((Dictionary) model.get("validations")).get(validation));
  }

  @Test
  void ambiguousNestedSchemasFailUnlessResolvedInContext() throws IOException {
    ConfigFactory factory = ConfigFactory.create().build();
    var first = factory.getSchema(Base.class);
    var second = ConfigFactory.create().build().getSchema(Base.class);
    ConfigDocBuilder exporter =
        new ConfigDocBuilder(factory)
            .withSchema(factory.getSchema(Root.class))
            .withSchema(first)
            .withSchema(second);

    var failure = assertThrows(IllegalArgumentException.class, () -> export(exporter));
    assertTrue(failure.getMessage().contains("targets at [1, 0, component]"));

    exporter.withBindingResolver((owner, property, path, type) ->
        type == Base.class ? (owner == first ? first : second) : null);
    Dictionary model = export(exporter);
    Object[] roots = (Object[]) model.get("roots");
    Dictionary root = (Dictionary) ((Dictionary) model.get("schemas")).get(roots[0]);
    assertEquals(roots[2], first(property(root, "targets"), "bindings").get("schema"));
  }

  private static Dictionary export(ConfigDocBuilder exporter) throws IOException {
    StringWriter writer = new StringWriter();
    exporter.generate(writer);
    return (Dictionary) new JsonParser(new StringReader(writer.toString())).parse();
  }

  private static Dictionary first(Dictionary object, String key) {
    return (Dictionary) ((Object[]) object.get(key))[0];
  }

  private static Dictionary property(Dictionary schema, String name) {
    for (Object value : (Object[]) schema.get("properties")) {
      Dictionary property = (Dictionary) value;
      if (name.equals(property.get("name"))) return property;
    }
    return null;
  }
}
