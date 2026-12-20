window.BENCHMARK_DATA = {
  "lastUpdate": 1797754750759,
  "repoUrl": "https://github.com/fishingnetstudios/config",
  "entries": {
    "Config JMH Benchmarks": [
      {
        "commit": {
          "author": {
            "email": "anhhuynh04.work@gmail.com",
            "name": "Anh Huynh",
            "username": "anhcraft"
          },
          "committer": {
            "email": "anhhuynh04.work@gmail.com",
            "name": "Anh Huynh",
            "username": "anhcraft"
          },
          "distinct": true,
          "id": "17e1148bfca78cde3222a020eebe69aa0ed47b01",
          "message": "ci(workflow): update Maven CI actions and dependencies",
          "timestamp": "2026-12-20T15:15:39+07:00",
          "tree_id": "4093df072d2963f476849bf99c058d07196ae2fd",
          "url": "https://github.com/fishingnetstudios/config/commit/17e1148bfca78cde3222a020eebe69aa0ed47b01"
        },
        "date": 1797754750329,
        "tool": "jmh",
        "benches": [
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.AdapterProviderBenchmark.useCacheableAdapter",
            "value": 4229.1711775387175,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.AdapterProviderBenchmark.useIndexedAdapter",
            "value": 3762.7714692276436,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.AdapterProviderBenchmark.useSimpleAdapter",
            "value": 4311.635540890154,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ConfigDocBenchmark.exportJson",
            "value": 106.63624021294254,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonParsingBenchmark.parsingJsonToDictionaryUsingCustom",
            "value": 20816.271879664688,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonParsingBenchmark.parsingJsonToDictionaryUsingGson",
            "value": 4160.861889158521,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonParsingBenchmark.parsingJsonToModelUsingCustom",
            "value": 26645.02868569493,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonParsingBenchmark.parsingJsonToModelUsingGson",
            "value": 4489.484734438874,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonWritingBenchmark.writingJsonFromDictionaryUsingCustom",
            "value": 20675.960390638913,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonWritingBenchmark.writingJsonFromDictionaryUsingGson",
            "value": 9009.211957528376,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonWritingBenchmark.writingJsonFromModelUsingCustom",
            "value": 24532.28192795278,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonWritingBenchmark.writingJsonFromModelUsingGson",
            "value": 9204.93161924514,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ModelConversionBenchmark.denormalizeDictionary [size=5] ( {\"size\":\"5\"} )",
            "value": 5.965490975431392,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ModelConversionBenchmark.denormalizeDictionary [size=100] ( {\"size\":\"100\"} )",
            "value": 111.56580796857811,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ModelConversionBenchmark.normalizeModel [size=5] ( {\"size\":\"5\"} )",
            "value": 3.997679155779333,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ModelConversionBenchmark.normalizeModel [size=100] ( {\"size\":\"100\"} )",
            "value": 78.03469525402743,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          }
        ]
      }
    ]
  }
}