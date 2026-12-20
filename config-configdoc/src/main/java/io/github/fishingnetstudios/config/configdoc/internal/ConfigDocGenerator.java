package io.github.fishingnetstudios.config.configdoc.internal;

import io.github.fishingnetstudios.config.ConfigFactory;
import io.github.fishingnetstudios.config.Dictionary;
import io.github.fishingnetstudios.config.SchemalessDictionary;
import io.github.fishingnetstudios.config.adapter.TypeInferencer;
import io.github.fishingnetstudios.config.adapter.defaults.EnumAdapter;
import io.github.fishingnetstudios.config.blueprint.ClassProperty;
import io.github.fishingnetstudios.config.blueprint.ClassSchema;
import io.github.fishingnetstudios.config.blueprint.DictionaryProperty;
import io.github.fishingnetstudios.config.blueprint.DictionarySchema;
import io.github.fishingnetstudios.config.blueprint.Processor;
import io.github.fishingnetstudios.config.blueprint.Property;
import io.github.fishingnetstudios.config.blueprint.Schema;
import io.github.fishingnetstudios.config.configdoc.ConfigDocBuilder.SchemaBindingResolver;
import io.github.fishingnetstudios.config.type.ComplexTypes;
import io.github.fishingnetstudios.config.type.TypeResolver;
import io.github.fishingnetstudios.config.validate.check.Validation;
import java.lang.reflect.*;
import java.util.*;
import java.util.function.Predicate;

public final class ConfigDocGenerator {
  private final ConfigFactory factory;
  private final List<Schema<?>> roots;
  private final SchemaBindingResolver bindingResolver;
  private final Predicate<Class<?>> unresolvedTypePredicate;
  private final Map<Schema<?>, String> schemaIds = new IdentityHashMap<>();
  private final Map<Type, String> typeIds = new HashMap<>();
  private final Map<Validation, String> validationIds = new IdentityHashMap<>();
  private final Map<Class<?>, List<ClassSchema>> suppliedClasses = new HashMap<>();
  private final Map<Class<?>, ClassSchema> scannedClasses = new HashMap<>();
  private final Dictionary schemas = new SchemalessDictionary();
  private final Dictionary types = new SchemalessDictionary();
  private final Dictionary validations = new SchemalessDictionary();

  public ConfigDocGenerator(
      ConfigFactory factory,
      List<Schema<?>> roots,
      SchemaBindingResolver bindingResolver,
      Predicate<Class<?>> unresolvedTypePredicate) {
    this.factory = factory;
    this.roots = List.copyOf(roots);
    this.bindingResolver = bindingResolver;
    this.unresolvedTypePredicate = unresolvedTypePredicate;
    for (Schema<?> root : roots) {
      if (root instanceof ClassSchema) {
        ClassSchema schema = (ClassSchema) root;
        if (unresolvedTypePredicate.test(schema.type())) {
          throw new IllegalArgumentException("Unresolved root type: " + schema.type().getName());
        }
        List<ClassSchema> candidates =
            suppliedClasses.computeIfAbsent(schema.type(), ignored -> new ArrayList<>());
        if (candidates.stream().noneMatch(candidate -> candidate == schema)) candidates.add(schema);
      }
    }
  }

  public Dictionary build() {
    String[] rootIds = roots.stream().map(this::schemaId).distinct().toArray(String[]::new);
    return object(
        "formatVersion",
        "1.0",
        "roots",
        rootIds,
        "schemas",
        schemas,
        "types",
        types,
        "validations",
        validations);
  }

  private String schemaId(Schema<?> schema) {
    String existing = schemaIds.get(schema);
    if (existing != null) return existing;

    String id = "s" + (schemaIds.size() + 1);
    schemaIds.put(schema, id);
    Dictionary definition;
    if (schema instanceof ClassSchema) {
      definition = object("kind", "class", "type", typeId(((ClassSchema) schema).type()));
    } else if (schema instanceof DictionarySchema) {
      definition = object("kind", "dictionary");
    } else {
      throw new IllegalArgumentException("Unsupported schema implementation: " + schema.getClass());
    }
    schemas.put(id, definition);
    definition.put(
        "properties",
        schema.properties().stream()
            .map(property -> property(schema, property))
            .toArray(Dictionary[]::new));
    if (schema instanceof ClassSchema) addShapes(definition, (ClassSchema) schema);
    return id;
  }

  private Dictionary property(Schema<?> owner, Property property) {
    Type type = unwrap(property.type());
    Dictionary definition =
        object(
            "name", property.name(),
            "aliases", property.aliases().toArray(String[]::new),
            "description", property.description().toArray(String[]::new),
            "type", typeId(type),
            "validations",
                property.validator().validations().stream()
                    .map(this::validationId)
                    .toArray(String[]::new));
    List<Dictionary> bindings = new ArrayList<>();
    if (property instanceof ClassProperty) {
      ClassProperty field = (ClassProperty) property;
      definition.putAll(
          object(
              "fieldName",
              field.field().getName(),
              "optional",
              field.isOptional(),
              "constant",
              field.isConstant(),
              "transient",
              field.isTransient(),
              "fallback",
              field.isFallback(),
              "discriminator",
              field.isDiscriminator()));
      addProcessor(definition, "normalizer", field.normalizer());
      addProcessor(definition, "denormalizer", field.denormalizer());
      collectBindings((ClassSchema) owner, field, type, new ArrayList<>(), bindings);
    } else if (property instanceof DictionaryProperty) {
      DictionarySchema nested = ((DictionaryProperty) property).schema();
      if (nested != null) {
        Object[] path = component(type) == null ? new Object[0] : new Object[] {"component"};
        bindings.add(object("path", path, "schema", schemaId(nested)));
      }
    }
    if (!bindings.isEmpty()) definition.put("bindings", bindings.toArray(Dictionary[]::new));
    return definition;
  }

  private void addProcessor(Dictionary property, String direction, Processor processor) {
    if (processor == null) return;
    property.put(direction, object("strategy", processor.strategy().name()));
  }

  private void collectBindings(
      ClassSchema owner,
      ClassProperty property,
      Type type,
      List<Object> path,
      List<Dictionary> bindings) {
    Type element = component(type);
    if (element != null) {
      path.add("component");
      collectBindings(owner, property, unwrap(element), path, bindings);
      path.remove(path.size() - 1);
      return;
    }
    Type raw = type;
    if (type instanceof ParameterizedType) raw = ((ParameterizedType) type).getRawType();
    if (raw instanceof Class<?>) {
      ClassSchema target = resolveBinding(owner, property, (Class<?>) raw, path);
      if (target != null) bindings.add(object("path", path.toArray(), "schema", schemaId(target)));
    }
    if (type instanceof ParameterizedType) {
      Type[] arguments = ((ParameterizedType) type).getActualTypeArguments();
      for (int i = 0; i < arguments.length; i++) {
        path.add(i);
        collectBindings(owner, property, unwrap(arguments[i]), path, bindings);
        path.remove(path.size() - 1);
      }
    }
  }

  private ClassSchema resolveBinding(
      ClassSchema owner, ClassProperty property, Class<?> raw, List<Object> path) {
    if (unresolvedTypePredicate.test(raw)) return null;
    ClassSchema explicit = bindingResolver.resolve(owner, property, List.copyOf(path), raw);
    if (explicit != null) {
      if (explicit.type() != raw) {
        throw new IllegalArgumentException(
            "Binding for "
                + owner.type().getName()
                + "."
                + property.name()
                + " at "
                + path
                + " must target "
                + raw.getName());
      }
      return explicit;
    }
    List<ClassSchema> candidates = suppliedClasses.getOrDefault(raw, List.of());
    if (candidates.size() > 1) {
      StringJoiner ids = new StringJoiner(", ");
      for (ClassSchema candidate : candidates) {
        ids.add("root " + (indexOfRoot(candidate) + 1));
      }
      throw new IllegalArgumentException(
          "Ambiguous schema binding for "
              + owner.type().getName()
              + "."
              + property.name()
              + " at "
              + path
              + " ("
              + raw.getName()
              + "): "
              + ids);
    }
    if (raw == owner.type()) return owner;
    if (candidates.size() == 1) return candidates.get(0);
    if (factory == null || raw == Object.class || !ComplexTypes.isNormalClassOrAbstract(raw)) {
      return null;
    }
    var adapter = factory.getTypeAdapter(raw);
    return adapter == null || adapter instanceof TypeInferencer ? scan(raw) : null;
  }

  private int indexOfRoot(Schema<?> schema) {
    for (int i = 0; i < roots.size(); i++) if (roots.get(i) == schema) return i;
    throw new IllegalStateException("Expected a root schema");
  }

  private ClassSchema scan(Class<?> type) {
    return scannedClasses.computeIfAbsent(type, factory::getSchema);
  }

  private void addShapes(Dictionary definition, ClassSchema schema) {
    if (schema.effectiveDiscriminators().isEmpty()) return;
    if (factory == null) {
      throw new IllegalStateException(
          "A scanning ConfigFactory is required to export shapes for " + schema.type().getName());
    }
    List<Dictionary> mappings = new ArrayList<>();
    factory
        .getShapeRegistry()
        .mappings(schema)
        .forEach((property, targets) ->
            targets.forEach((value, target) -> {
              if (unresolvedTypePredicate.test(target)) {
                typeId(target);
                return;
              }
              List<ClassSchema> supplied = suppliedClasses.getOrDefault(target, List.of());
              ClassSchema targetSchema = supplied.size() == 1 ? supplied.get(0) : scan(target);
              mappings.add(
                  object("property", property, "value", value, "schema", schemaId(targetSchema)));
            }));
    definition.put("shapes", mappings.toArray(Dictionary[]::new));
  }

  private String validationId(Validation validation) {
    return validationIds.computeIfAbsent(
        validation,
        check -> {
          String id = "v" + (validationIds.size() + 1);
          validations.put(id, object("type", typeId(check.getClass()), "message", check.message()));
          return id;
        });
  }

  private String typeId(Type input) {
    Type type = unwrap(input);
    String existing = typeIds.get(type);
    if (existing != null) return existing;

    String id = "t" + (typeIds.size() + 1);
    typeIds.put(type, id);
    Dictionary definition = new SchemalessDictionary();
    types.put(id, definition);
    definition.putAll(describeType(type));
    return id;
  }

  private Dictionary describeType(Type type) {
    Type element = component(type);
    if (element != null) return object("kind", "array", "component", typeId(element));
    if (type instanceof Class<?>) {
      Class<?> clazz = (Class<?>) type;
      if (unresolvedTypePredicate.test(clazz)) {
        return object("kind", "class", "name", clazz.getName(), "unresolved", true);
      }
      if (clazz.isEnum()) return enumType(clazz);
      return object("kind", clazz.isPrimitive() ? "primitive" : "class", "name", clazz.getName());
    }
    if (type instanceof ParameterizedType) {
      ParameterizedType parameterized = (ParameterizedType) type;
      Dictionary result =
          object(
              "kind",
              "parameterized",
              "raw",
              typeId(parameterized.getRawType()),
              "arguments",
              typeIds(parameterized.getActualTypeArguments()));
      if (parameterized.getOwnerType() != null)
        result.put("owner", typeId(parameterized.getOwnerType()));
      return result;
    }
    if (type instanceof WildcardType) {
      WildcardType wildcard = (WildcardType) type;
      return object(
          "kind",
          "wildcard",
          "upperBounds",
          typeIds(wildcard.getUpperBounds()),
          "lowerBounds",
          typeIds(wildcard.getLowerBounds()));
    }
    if (type instanceof TypeVariable<?>) {
      TypeVariable<?> variable = (TypeVariable<?>) type;
      return object(
          "kind",
          "variable",
          "name",
          variable.getName(),
          "declaration",
          declaration(variable.getGenericDeclaration()),
          "bounds",
          typeIds(variable.getBounds()));
    }
    throw new IllegalArgumentException("Unsupported Java type: " + type);
  }

  private Dictionary declaration(GenericDeclaration declaration) {
    if (declaration instanceof Class<?>) {
      return object("kind", "class", "type", typeId((Class<?>) declaration));
    }
    Executable executable = (Executable) declaration;
    Dictionary context =
        object(
            "kind",
            executable instanceof Method ? "method" : "constructor",
            "type",
            typeId(executable.getDeclaringClass()),
            "parameters",
            typeIds(executable.getParameterTypes()));
    if (executable instanceof Method) {
      context.put("name", executable.getName());
      context.put("returnType", typeId(((Method) executable).getReturnType()));
    }
    return context;
  }

  private Dictionary enumType(Class<?> type) {
    boolean defaultAdapter =
        factory != null && factory.getTypeAdapter(type) == EnumAdapter.INSTANCE;
    Object[] constants = type.getEnumConstants();
    Dictionary[] entries = new Dictionary[constants.length];
    for (int i = 0; i < constants.length; i++) {
      Enum<?> constant = (Enum<?>) constants[i];
      entries[i] = object("name", constant.name());
      if (defaultAdapter) {
        entries[i].put(
            "value",
            EnumAdapter.INSTANCE.simplify(factory.createContext(), enumClass(type), constant));
      }
    }
    return object("kind", "enum", "name", type.getName(), "constants", entries);
  }

  @SuppressWarnings({"rawtypes", "unchecked"})
  private static Class<? extends Enum> enumClass(Class<?> type) {
    return (Class<? extends Enum>) type;
  }

  private String[] typeIds(Type[] references) {
    return Arrays.stream(references).map(this::typeId).toArray(String[]::new);
  }

  private static Type unwrap(Type type) {
    return type instanceof TypeResolver ? ((TypeResolver) type).provideType() : type;
  }

  private static Type component(Type type) {
    if (type instanceof GenericArrayType)
      return ((GenericArrayType) type).getGenericComponentType();
    return type instanceof Class<?> ? ((Class<?>) type).getComponentType() : null;
  }

  private static Dictionary object(Object... pairs) {
    Dictionary object = new SchemalessDictionary();
    for (int i = 0; i < pairs.length; i += 2) object.put((String) pairs[i], pairs[i + 1]);
    return object;
  }
}
