package io.github.fishingnetstudios.config.benchmark.execution;

import io.github.fishingnetstudios.config.benchmark.common.Store;
import io.github.fishingnetstudios.config.ConfigFactory;
import io.github.fishingnetstudios.config.ConfigNormalizer;
import io.github.fishingnetstudios.config.adapter.CacheableAdapterProvider;
import io.github.fishingnetstudios.config.adapter.IndexedAdapterProvider;
import io.github.fishingnetstudios.config.adapter.SimpleAdapterProvider;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@State(Scope.Benchmark)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(time = 1, iterations = 3)
@Fork(1)
public class AdapterProviderBenchmark {
  private Store model;
  private ConfigNormalizer normalizerUsingSimpleAdapter;
  private ConfigNormalizer normalizerUsingIndexedAdapter;
  private ConfigNormalizer normalizerUsingCacheableAdapter;

  @Setup
  public void setup() {
    model = Store.createDummy();
    normalizerUsingSimpleAdapter = ConfigFactory.create().useAdapterProvider(SimpleAdapterProvider.class).build().getNormalizer();
    normalizerUsingIndexedAdapter = ConfigFactory.create().useAdapterProvider(IndexedAdapterProvider.class).build().getNormalizer();
    normalizerUsingCacheableAdapter = ConfigFactory.create().useAdapterProvider(CacheableAdapterProvider.class).build().getNormalizer();
  }

  @Benchmark
  public void useSimpleAdapter(Blackhole hell) throws Exception {
    hell.consume(normalizerUsingSimpleAdapter.normalize(model));
  }

  @Benchmark
  public void useIndexedAdapter(Blackhole hell) throws Exception {
    hell.consume(normalizerUsingIndexedAdapter.normalize(model));
  }

  @Benchmark
  public void useCacheableAdapter(Blackhole hell) throws Exception {
    hell.consume(normalizerUsingCacheableAdapter.normalize(model));
  }
}
