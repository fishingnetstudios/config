package io.github.fishingnetstudios.config.benchmark.execution;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.fishingnetstudios.config.ConfigFactory;
import io.github.fishingnetstudios.config.benchmark.common.Store;
import io.github.fishingnetstudios.config.blueprint.Schema;
import io.github.fishingnetstudios.config.configdoc.ConfigDocBuilder;
import java.io.IOException;
import java.io.StringWriter;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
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
public class ConfigDocBenchmark {
  private ConfigFactory factory;
  private Schema<?> root;

  @Setup
  public void setup() throws IOException {
    factory = ConfigFactory.create().build();
    root = factory.getSchema(Store.class);

    JsonObject document = JsonParser.parseString(exportJson()).getAsJsonObject();
    JsonArray roots = document.getAsJsonArray("roots");
    JsonObject schemas = document.getAsJsonObject("schemas");
    if (roots.size() != 1 || !schemas.has(roots.get(0).getAsString()) || schemas.size() != 4) {
      throw new IllegalStateException("ConfigDoc did not export the Store root and its nested schemas");
    }
  }

  @Benchmark
  public String exportJson() throws IOException {
    StringWriter output = new StringWriter();
    new ConfigDocBuilder(factory).withSchema(root).generate(output);
    return output.toString();
  }
}
