package io.github.fishingnetstudios.config.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.fishingnetstudios.config.ConfigFactory;
import io.github.fishingnetstudios.config.context.Context;
import java.lang.reflect.Type;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.Test;

public class TypeAdapterTest {
  @Test
  public void test() {
    ConfigFactory cf = ConfigFactory.create().adaptType(String.class, new CustomAdapter()).build();
    assertEquals(
        "foo", cf.getTypeAdapter(String.class).simplify(cf.createContext(), String.class, " foo "));
  }

  public static class CustomAdapter implements TypeAdapter<String> {

    @Override
    public @Nullable Object simplify(
        @NotNull Context ctx, @NotNull Class<? extends String> sourceType, @NotNull String value) {
      return value.trim();
    }

    @Override
    public @Nullable String complexify(
        @NotNull Context ctx, @NotNull Object value, @NotNull Type targetType) {
      return String.valueOf(value);
    }
  }
}
