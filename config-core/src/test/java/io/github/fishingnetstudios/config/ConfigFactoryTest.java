package io.github.fishingnetstudios.config;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ConfigFactoryTest {
  @Test
  void builderAppliesUpdatedSettingsAndAssemblersToLaterFactories() {
    ConfigFactory.Builder builder = ConfigFactory.create();
    ConfigFactory first = builder.build();
    InstanceAssembler assembler =
        ConfigFactory.create().build().getInstanceFactory().getInstanceAssembler(Sample.class);

    ConfigFactory second =
        builder
            .enableNormalizerSetting(SettingFlag.Normalizer.DEEP_CLONE)
            .enableDenormalizerSetting(SettingFlag.Denormalizer.DEEP_CLONE)
            .useInstanceAssembler(Sample.class, assembler)
            .build();

    assertFalse(first.getNormalizer().getSettings().contains(SettingFlag.Normalizer.DEEP_CLONE));
    assertFalse(
        first.getDenormalizer().getSettings().contains(SettingFlag.Denormalizer.DEEP_CLONE));
    assertNotSame(assembler, first.getInstanceFactory().getInstanceAssembler(Sample.class));
    assertTrue(second.getNormalizer().getSettings().contains(SettingFlag.Normalizer.DEEP_CLONE));
    assertTrue(
        second.getDenormalizer().getSettings().contains(SettingFlag.Denormalizer.DEEP_CLONE));
    assertSame(assembler, second.getInstanceFactory().getInstanceAssembler(Sample.class));
  }

  private static class Sample {}
}
