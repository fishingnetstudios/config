package io.github.fishingnetstudios.config.internal;

import io.github.fishingnetstudios.config.ConfigFactory;
import io.github.fishingnetstudios.config.ShapeRegistry;
import io.github.fishingnetstudios.config.blueprint.ClassProperty;
import io.github.fishingnetstudios.config.blueprint.ClassSchema;
import io.github.fishingnetstudios.config.context.Context;
import io.github.fishingnetstudios.config.error.ShapeLinkingAmbiguityException;
import io.github.fishingnetstudios.config.error.ShapeResolutionException;
import io.github.fishingnetstudios.config.meta.Shape;
import io.github.fishingnetstudios.config.type.ComplexTypes;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@ApiStatus.Internal
public class ShapeRegistryImpl implements ShapeRegistry {
  private final Map<Field, Map<String, Class<?>>> shapes = new HashMap<>();
  private final ConfigFactory factory;
  private ClassValue<Discriminator[]> lookups = newLookups();

  public ShapeRegistryImpl(@NotNull ConfigFactory factory) {
    this.factory = factory;
  }

  @Override
  public void register(@NotNull Class<?> clazz) {
    Shape[] annotations = clazz.getAnnotationsByType(Shape.class);
    if (annotations.length == 0) return;

    Class<?> parent = clazz.getSuperclass();
    if (parent == null || parent == Object.class || !ComplexTypes.isNormalClassOrAbstract(parent)) {
      return;
    }

    Map<String, String> values;
    if (annotations.length == 1) {
      values = Map.of(annotations[0].discriminator(), annotations[0].value());
    } else {
      values = new HashMap<>();
      for (Shape shape : annotations) {
        values.put(shape.discriminator(), shape.value());
      }
    }

    // Distinct ancestors may each declare a discriminator with the same field name.
    for (ClassSchema schema = factory.getSchema(parent); schema != null; schema = schema.parent()) {
      for (Map.Entry<String, String> entry : values.entrySet()) {
        ClassProperty property = schema.declaredPropertyByField(entry.getKey());
        if (property == null || !schema.effectiveDiscriminatorNames().contains(entry.getKey())) {
          continue;
        }
        link(property.field(), entry.getValue(), clazz);
      }
    }
  }

  private void link(Field field, String value, Class<?> clazz) {
    Map<String, Class<?>> subtypes = shapes.get(field);
    if (subtypes == null) {
      subtypes = new HashMap<>();
      shapes.put(field, subtypes);
      // A new field can change lookup order for any subclass. Existing maps are shared.
      lookups = newLookups();
    }

    Class<?> existing = subtypes.putIfAbsent(value, clazz);
    if (existing == null || existing == clazz) return;
    if (existing.isAssignableFrom(clazz)) {
      subtypes.put(value, clazz);
    } else if (!clazz.isAssignableFrom(existing)) {
      throw new ShapeLinkingAmbiguityException(
          "Ambiguous shape linking: "
              + existing.getName()
              + " [existing] and "
              + clazz.getName()
              + " [new] ---> "
              + field.getName()
              + " [discriminator] from "
              + field.getDeclaringClass().getName());
    }
  }

  @Override
  public @NotNull Map<String, Map<String, Class<?>>> mappings(@NotNull ClassSchema schema) {
    Class<?> base = schema.type();
    Map<String, Map<String, Class<?>>> result = new LinkedHashMap<>();
    for (ClassProperty discriminator : schema.effectiveDiscriminators()) {
      Map<String, Class<?>> registered = shapes.get(discriminator.field());
      if (registered == null) continue;
      Map<String, Class<?>> compatible = new TreeMap<>();
      registered.forEach((value, target) -> {
        if (target != base && base.isAssignableFrom(target)) compatible.put(value, target);
      });
      if (!compatible.isEmpty()) {
        result.put(discriminator.name(), Collections.unmodifiableMap(compatible));
      }
    }
    return Collections.unmodifiableMap(result);
  }

  private ClassValue<Discriminator[]> newLookups() {
    return new ClassValue<>() {
      @Override
      protected Discriminator[] computeValue(Class<?> type) {
        List<Discriminator> linked = new ArrayList<>();
        for (ClassProperty property : factory.getSchema(type).effectiveDiscriminators()) {
          Field field = property.field();
          Map<String, Class<?>> subtypes = shapes.get(field);
          if (subtypes != null) linked.add(new Discriminator(field, subtypes));
        }
        return linked.toArray(new Discriminator[0]);
      }
    };
  }

  @Override
  public @Nullable Class<?> solve(@NotNull Context ctx, @NotNull Object base) {
    Class<?> baseClass = base.getClass();
    for (Discriminator discriminator : lookups.get(baseClass)) {
      Object value;
      try {
        value = discriminator.field.get(base);
      } catch (IllegalAccessException e) {
        throw new ShapeResolutionException(
            ctx, "Cannot solve shape for type " + baseClass.getName(), e);
      }
      String key = (String) factory.getDenormalizer().denormalize(ctx, value, String.class);
      Class<?> subtype = discriminator.subtypes.get(key);
      // An inherited discriminator can resolve to the base itself or a sibling.
      if (subtype != null && subtype != baseClass && baseClass.isAssignableFrom(subtype)) {
        return subtype;
      }
    }
    return null;
  }

  private static final class Discriminator {
    final Field field;
    final Map<String, Class<?>> subtypes;

    Discriminator(Field field, Map<String, Class<?>> subtypes) {
      this.field = field;
      this.subtypes = subtypes;
    }
  }
}
