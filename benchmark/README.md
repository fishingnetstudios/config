# Config benchmarks

Run these commands from the repository root. The first command installs Config Core, Config JSON, and ConfigDoc from your checkout. The second builds the standalone JMH suite and copies its dependencies.

```sh
mvn -pl config-configdoc -am install
mvn -f benchmark/pom.xml clean package dependency:copy-dependencies
```

If the reactor version differs from `config.version` in [the benchmark POM](pom.xml), pass `-Dconfig.version=<reactor-version>` to the second command. When switching checkouts that share a version, repeat both commands so JMH uses the current build.

On Windows PowerShell, list the cases and run a short smoke test with the following commands. On macOS and Linux, use `:` as the classpath separator.

```powershell
$benchmarkClasspath = 'benchmark/target/classes;benchmark/target/dependency/*'
java -cp $benchmarkClasspath io.github.fishingnetstudios.config.benchmark.BenchmarkRunner -l
java -cp $benchmarkClasspath io.github.fishingnetstudios.config.benchmark.BenchmarkRunner -f 1 -wi 0 -i 1 -r 100ms -foe true
```

| JMH filter | Timed work |
| --- | --- |
| `ModelConversionBenchmark` | Default-factory normalization and denormalization of prepared Store fixtures with 5 or 100 products and the same number of transactions. Denormalization starts from a prepared dictionary. |
| `ConfigDocBenchmark` | ConfigDoc library export of a nested Store schema to compact JSON in memory. Setup prepares the root and warms schema caches. |
| `JsonParsingBenchmark` | Gson and Config JSON parsing to a tree or a Java model. |
| `JsonWritingBenchmark` | Gson and Config JSON writing from a Java model or a prepared dictionary. The Config JSON model case includes normalization. |
| `AdapterProviderBenchmark` | Normalization with the simple, indexed, and cacheable adapter providers. |

For a measurement run, pass the desired filter and use the benchmark's configured iterations and warmup. Record the checkout, JDK, and JMH settings with the results.

```powershell
java -cp $benchmarkClasspath io.github.fishingnetstudios.config.benchmark.BenchmarkRunner 'ModelConversionBenchmark|ConfigDocBenchmark'
```
