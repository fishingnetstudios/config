package io.github.fishingnetstudios.config.adapter.defaults;

import static org.junit.jupiter.api.Assertions.*;

import io.github.fishingnetstudios.config.ConfigFactory;
import io.github.fishingnetstudios.config.Dictionary;
import io.github.fishingnetstudios.config.SchemalessDictionary;
import io.github.fishingnetstudios.config.SettingFlag;
import io.github.fishingnetstudios.config.context.Context;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class DictionaryAdapterTest {
  private static Context context;
  private static DictionaryAdapter adapter;

  @BeforeAll
  public static void setUp() {
    context = ConfigFactory.create().build().createContext();
    adapter = new DictionaryAdapter();
  }

  @Test
  public void throwWhenSimplify() {
    assertThrowsExactly(
        UnsupportedOperationException.class,
        () -> {
          adapter.simplify(context, Dictionary.class, new SchemalessDictionary());
        });
  }

  @Test
  public void testShallowComplexify() {
    Dictionary dict = new SchemalessDictionary();
    dict.put("foo", "bar");
    assertSame(dict, adapter.complexify(context, dict, Dictionary.class));
  }

  @Test
  public void testDeepComplexify() {
    Context deepContext =
        ConfigFactory.create()
            .enableNormalizerSetting(SettingFlag.Normalizer.DEEP_CLONE)
            .enableDenormalizerSetting(SettingFlag.Denormalizer.DEEP_CLONE)
            .build()
            .createContext();
    Dictionary dict = new SchemalessDictionary();
    dict.put("foo", "bar");
    assertNotSame(dict, adapter.complexify(deepContext, dict, Dictionary.class));
    assertEquals("bar", adapter.complexify(deepContext, dict, Dictionary.class).get("foo"));
  }
}
