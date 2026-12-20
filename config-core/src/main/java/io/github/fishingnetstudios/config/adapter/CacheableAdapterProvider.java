package io.github.fishingnetstudios.config.adapter;

import java.util.LinkedHashMap;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A cacheable adapter provider can cache previous type adapter lookup.
 */
public class CacheableAdapterProvider extends IndexedAdapterProvider {
  private final ClassValue<TypeAdapter<?>> resolvedAdapters =
      new ClassValue<>() {
        @Override
        protected TypeAdapter<?> computeValue(Class<?> type) {
          return CacheableAdapterProvider.super.getTypeAdapter(type);
        }
      };

  public CacheableAdapterProvider(@NotNull LinkedHashMap<Class<?>, TypeAdapter<?>> typeAdapters) {
    super(typeAdapters);
  }

  @SuppressWarnings("unchecked")
  @Override
  public @Nullable <T> TypeAdapter<T> getTypeAdapter(@NotNull Class<T> type) {
    return (TypeAdapter<T>) resolvedAdapters.get(type);
  }
}
