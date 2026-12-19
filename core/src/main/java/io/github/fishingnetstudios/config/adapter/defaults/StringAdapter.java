package io.github.fishingnetstudios.config.adapter.defaults;

import io.github.fishingnetstudios.config.adapter.TypeAnnotator;
import io.github.fishingnetstudios.config.context.Context;
import java.lang.reflect.Type;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class StringAdapter implements TypeAnnotator<String> {
  public static final StringAdapter INSTANCE = new StringAdapter();

  @Override
  public @Nullable String complexify(
      @NotNull Context ctx, @NotNull Object value, @NotNull Type targetType) {
    return String.valueOf(value);
  }
}
