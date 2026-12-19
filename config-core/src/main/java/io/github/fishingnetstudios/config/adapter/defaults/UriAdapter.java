package io.github.fishingnetstudios.config.adapter.defaults;

import io.github.fishingnetstudios.config.adapter.TypeAdapter;
import io.github.fishingnetstudios.config.context.Context;
import io.github.fishingnetstudios.config.error.InvalidValueException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.URISyntaxException;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class UriAdapter implements TypeAdapter<URI> {
  public static final UriAdapter INSTANCE = new UriAdapter();

  @Override
  public @Nullable Object simplify(
      @NotNull Context ctx, @NotNull Class<? extends URI> sourceType, @NotNull URI value) {
    return value.toString();
  }

  @Override
  public @Nullable URI complexify(
      @NotNull Context ctx, @NotNull Object value, @NotNull Type targetType) {
    if (!(value instanceof String)) {
      return null;
    }
    try {
      return new URI(value.toString().trim());
    } catch (URISyntaxException e) {
      throw new InvalidValueException(ctx, String.format("'%s' is not a valid URI", value), e);
    }
  }
}
