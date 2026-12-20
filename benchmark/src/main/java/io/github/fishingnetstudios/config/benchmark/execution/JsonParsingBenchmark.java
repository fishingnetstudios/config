package io.github.fishingnetstudios.config.benchmark.execution;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import io.github.fishingnetstudios.config.benchmark.common.Store;
import io.github.fishingnetstudios.config.ConfigDenormalizer;
import io.github.fishingnetstudios.config.ConfigFactory;
import io.github.fishingnetstudios.config.SettingFlag;
import io.github.fishingnetstudios.config.json.JsonParser;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@State(Scope.Benchmark)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(time = 1, iterations = 3)
@Measurement(time = 1, iterations = 5)
@Fork(1)
public class JsonParsingBenchmark {
  private ConfigDenormalizer denormalizer;
  private Gson gson;
  private String json;

  @Setup
  public void setup() throws Exception {
    ConfigFactory fac = ConfigFactory.create()
      .enableDenormalizerSetting(SettingFlag.Denormalizer.DISABLE_VALIDATION)
      .build();
    denormalizer = fac.getDenormalizer();
    gson = new Gson();
    json = gson.toJson(Store.createDummy());
    JsonParser parser = new JsonParser(new BufferedReader(new StringReader(json)));
    denormalizer.denormalize(parser.parse(), Store.class);
  }

  @Benchmark
  public void parsingJsonToModelUsingGson(Blackhole hell) {
    hell.consume(gson.fromJson(json, Store.class));
  }

  @Benchmark
  public void parsingJsonToModelUsingCustom(Blackhole hell) throws Exception {
    StringReader sr = new StringReader(json);
    JsonParser jp = new JsonParser(new BufferedReader(sr));
    hell.consume(denormalizer.denormalize(jp.parse(), Store.class));
  }

  @Benchmark
  public void parsingJsonToDictionaryUsingGson(Blackhole hell) {
    hell.consume(gson.fromJson(json, JsonObject.class));
  }

  @Benchmark
  public void parsingJsonToDictionaryUsingCustom(Blackhole hell) throws IOException {
    StringReader sr = new StringReader(json);
    JsonParser jp = new JsonParser(new BufferedReader(sr));
    hell.consume(jp.parse());
  }
}
