package io.github.fishingnetstudios.config.adapter.defaults;

import io.github.fishingnetstudios.config.SettingFlag;
import io.github.fishingnetstudios.config.adapter.TypeAnnotator;
import io.github.fishingnetstudios.config.context.Context;
import io.github.fishingnetstudios.config.error.InvalidValueException;
import java.lang.reflect.Type;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class LongAdapter implements TypeAnnotator<Long> {
  public static final LongAdapter INSTANCE = new LongAdapter();

  @Override
  public @Nullable Long complexify(
      @NotNull Context ctx, @NotNull Object value, @NotNull Type targetType) {
    if (value instanceof Number) return ((Number) value).longValue();
    else if (value instanceof String) {
      try {
        String str = ((String) value).trim();
        boolean strict =
            ctx.getFactory()
                .getDenormalizer()
                .getSettings()
                .contains(SettingFlag.Denormalizer.STRICT_NUMBER_PARSING);
        try {
          return Long.parseLong(str);
        } catch (NumberFormatException e) {
          if (strict) throw e;
          return (long) Double.parseDouble(str);
        }
      } catch (NumberFormatException e) {
        throw new InvalidValueException(
            ctx, String.format("Cannot convert '%s' to long", value), e);
      }
    } else if (value instanceof Boolean)
      return complexify(ctx, ((Boolean) value) ? 1 : 0, targetType);
    else if (value instanceof Character) return (long) (Character) value;
    return null;
  }
}
