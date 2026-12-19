package io.github.fishingnetstudios.config.adapter.defaults;

import io.github.fishingnetstudios.config.Dictionary;
import io.github.fishingnetstudios.config.SettingFlag;
import io.github.fishingnetstudios.config.adapter.TypeAnnotator;
import io.github.fishingnetstudios.config.context.Context;
import java.lang.reflect.Type;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DictionaryAdapter implements TypeAnnotator<Dictionary> {
  public static final DictionaryAdapter INSTANCE = new DictionaryAdapter();

  @Override
  public @Nullable Dictionary complexify(
      @NotNull Context ctx, @NotNull Object value, @NotNull Type targetType) {
    if (value instanceof Dictionary) {
      if (ctx.getFactory()
          .getDenormalizer()
          .getSettings()
          .contains(SettingFlag.Denormalizer.DEEP_CLONE))
        return ((Dictionary) value).duplicate(true);
      return (Dictionary) value;
    }
    return null;
  }
}
