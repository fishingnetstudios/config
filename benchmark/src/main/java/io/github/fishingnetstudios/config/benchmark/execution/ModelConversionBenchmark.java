package io.github.fishingnetstudios.config.benchmark.execution;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.fishingnetstudios.config.ConfigDenormalizer;
import io.github.fishingnetstudios.config.ConfigFactory;
import io.github.fishingnetstudios.config.ConfigNormalizer;
import io.github.fishingnetstudios.config.Dictionary;
import io.github.fishingnetstudios.config.benchmark.common.Store;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

@BenchmarkMode(Mode.AverageTime)
@State(Scope.Thread)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(time = 1, iterations = 3)
@Measurement(time = 1, iterations = 5)
@Fork(1)
public class ModelConversionBenchmark {
  @Param({"5", "100"})
  public int size;

  private Store model;
  private Dictionary dictionary;
  private ConfigNormalizer normalizer;
  private ConfigDenormalizer denormalizer;

  @Setup
  public void setup() {
    ConfigFactory factory = ConfigFactory.create().build();
    normalizer = factory.getNormalizer();
    denormalizer = factory.getDenormalizer();
    model = Store.createFixture(size);
    dictionary = (Dictionary) normalizeModel();

    Gson gson = new Gson();
    JsonObject expectedDictionary = gson.toJsonTree(model).getAsJsonObject();
    for (JsonElement transaction : expectedDictionary.getAsJsonArray("transactions")) {
      transaction.getAsJsonObject().remove("totalWorth");
    }
    if (!expectedDictionary.equals(gson.toJsonTree(dictionary))) {
      throw new IllegalStateException("Normalization did not produce the expected Store dictionary");
    }

    JsonObject expectedModel = expectedDictionary.deepCopy();
    for (JsonElement transaction : expectedModel.getAsJsonArray("transactions")) {
      JsonObject fields = transaction.getAsJsonObject();
      // The fixture's denormalizer uses the details to set the total without retaining the array.
      JsonObject detail = fields.remove("details").getAsJsonArray().get(0).getAsJsonObject();
      fields.addProperty("totalWorth", detail.get("worth").getAsDouble()
          * detail.get("amount").getAsInt());
    }
    if (!expectedModel.equals(gson.toJsonTree(denormalizeDictionary()))) {
      throw new IllegalStateException("Denormalization did not produce the expected Store model");
    }
  }

  @Benchmark
  public Object normalizeModel() {
    return normalizer.normalize(model);
  }

  @Benchmark
  public Object denormalizeDictionary() {
    return denormalizer.denormalize(dictionary, Store.class);
  }
}
