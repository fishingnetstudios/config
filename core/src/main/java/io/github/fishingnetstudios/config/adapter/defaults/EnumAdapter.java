package io.github.fishingnetstudios.config.adapter.defaults;

import io.github.fishingnetstudios.config.adapter.TypeAdapter;
import io.github.fishingnetstudios.config.context.Context;
import io.github.fishingnetstudios.config.type.ComplexTypes;
import java.lang.reflect.Type;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("rawtypes")
public class EnumAdapter implements TypeAdapter<Enum> {
  public static final EnumAdapter INSTANCE = new EnumAdapter();

  @Override
  public @Nullable Object simplify(
      @NotNull Context ctx, @NotNull Class<? extends Enum> sourceType, @NotNull Enum value) {
    return value.name().toLowerCase();
  }

  @Override
  public @Nullable Enum complexify(
      @NotNull Context ctx, @NotNull Object value, @NotNull Type targetType) {
    if (value instanceof String) {
      try {
        //noinspection rawtypes,unchecked
        return Enum.valueOf(
            (Class) ComplexTypes.erasure(targetType), ((String) value).trim().toUpperCase());
      } catch (IllegalArgumentException | ClassNotFoundException ignored) {

      }
      // TODO add strict enum parsing
    }
    return null;
  }
}
