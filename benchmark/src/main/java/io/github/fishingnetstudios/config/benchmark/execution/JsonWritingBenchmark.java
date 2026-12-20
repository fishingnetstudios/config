package io.github.fishingnetstudios.config.benchmark.execution;

import com.google.gson.Gson;
import com.google.gson.JsonParser;
import io.github.fishingnetstudios.config.benchmark.common.Store;
import io.github.fishingnetstudios.config.ConfigFactory;
import io.github.fishingnetstudios.config.ConfigNormalizer;
import io.github.fishingnetstudios.config.Dictionary;
import io.github.fishingnetstudios.config.json.JsonWriter;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.io.IOException;
import java.io.StringWriter;
import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@State(Scope.Benchmark)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(time = 1, iterations = 3)
@Measurement(time = 1, iterations = 2)
@Fork(1)
public class JsonWritingBenchmark {
  private ConfigNormalizer normalizer;
  private Store model;
  private Gson gson;
  private Dictionary dictionary;

  @Setup
  public void setup() throws Exception {
    model = Store.createDummy();
    gson = new Gson();
    normalizer = ConfigFactory.create().build().getNormalizer();
    dictionary = (Dictionary) normalizer.normalize(model);
    if (!gson.toJsonTree(dictionary).equals(JsonParser.parseString(writeCustomJson(dictionary)))) {
      throw new IllegalStateException("The JSON writers produced different Store dictionaries");
    }
  }

  @Benchmark
  public void writingJsonFromModelUsingGson(Blackhole hell) {
    hell.consume(gson.toJson(model));
  }

  @Benchmark
  public void writingJsonFromModelUsingCustom(Blackhole hell) throws Exception {
    hell.consume(writeCustomJson(normalizer.normalize(model)));
  }

  @Benchmark
  public void writingJsonFromDictionaryUsingGson(Blackhole hell) {
    hell.consume(gson.toJson(dictionary));
  }

  @Benchmark
  public void writingJsonFromDictionaryUsingCustom(Blackhole hell) throws IOException {
    hell.consume(writeCustomJson(dictionary));
  }

  private String writeCustomJson(Object value) throws IOException {
    StringWriter output = new StringWriter();
    new JsonWriter(output).serialize(value);
    return output.toString();
  }
}
