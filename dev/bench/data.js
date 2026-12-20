window.BENCHMARK_DATA = {
  "lastUpdate": 1797759135449,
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
      },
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
          "id": "3b3a4f3e6063eb3e43e1688b2d1cd5c032ecc3b7",
          "message": "docs(readme): add installation instructions for Maven and Gradle",
          "timestamp": "2026-12-20T15:44:15+07:00",
          "tree_id": "fd47946f30ffcd0ec429e0747001b4575d648973",
          "url": "https://github.com/fishingnetstudios/config/commit/3b3a4f3e6063eb3e43e1688b2d1cd5c032ecc3b7"
        },
        "date": 1797756426385,
        "tool": "jmh",
        "benches": [
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.AdapterProviderBenchmark.useCacheableAdapter",
            "value": 3819.9007420706794,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.AdapterProviderBenchmark.useIndexedAdapter",
            "value": 3356.1323846191494,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.AdapterProviderBenchmark.useSimpleAdapter",
            "value": 4032.932277762261,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ConfigDocBenchmark.exportJson",
            "value": 46.55657842078331,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonParsingBenchmark.parsingJsonToDictionaryUsingCustom",
            "value": 7306.368228649539,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonParsingBenchmark.parsingJsonToDictionaryUsingGson",
            "value": 3379.54714123741,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonParsingBenchmark.parsingJsonToModelUsingCustom",
            "value": 12904.386945425755,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonParsingBenchmark.parsingJsonToModelUsingGson",
            "value": 3907.900182973249,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonWritingBenchmark.writingJsonFromDictionaryUsingCustom",
            "value": 8332.667866182226,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonWritingBenchmark.writingJsonFromDictionaryUsingGson",
            "value": 4583.832555385496,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonWritingBenchmark.writingJsonFromModelUsingCustom",
            "value": 11717.497375894334,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonWritingBenchmark.writingJsonFromModelUsingGson",
            "value": 5039.212715261961,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ModelConversionBenchmark.denormalizeDictionary [size=5] ( {\"size\":\"5\"} )",
            "value": 5.674135222736681,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ModelConversionBenchmark.denormalizeDictionary [size=100] ( {\"size\":\"100\"} )",
            "value": 107.02174299326403,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ModelConversionBenchmark.normalizeModel [size=5] ( {\"size\":\"5\"} )",
            "value": 4.595447168178232,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ModelConversionBenchmark.normalizeModel [size=100] ( {\"size\":\"100\"} )",
            "value": 72.1832977271782,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          }
        ]
      },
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
          "id": "4a31e78ccbafe20996d5478a64b54112b1350624",
          "message": "docs: add guidelines for writing property descriptions",
          "timestamp": "2026-12-20T16:28:58+07:00",
          "tree_id": "62b9d56fc994b0c689e22eac1dade2d07aa9c17c",
          "url": "https://github.com/fishingnetstudios/config/commit/4a31e78ccbafe20996d5478a64b54112b1350624"
        },
        "date": 1797759134663,
        "tool": "jmh",
        "benches": [
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.AdapterProviderBenchmark.useCacheableAdapter",
            "value": 4071.728051804649,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.AdapterProviderBenchmark.useIndexedAdapter",
            "value": 4544.216008583001,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.AdapterProviderBenchmark.useSimpleAdapter",
            "value": 4372.8324455675765,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ConfigDocBenchmark.exportJson",
            "value": 103.87587484555374,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonParsingBenchmark.parsingJsonToDictionaryUsingCustom",
            "value": 19829.064311060523,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonParsingBenchmark.parsingJsonToDictionaryUsingGson",
            "value": 4912.197698346115,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonParsingBenchmark.parsingJsonToModelUsingCustom",
            "value": 25516.758991142877,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonParsingBenchmark.parsingJsonToModelUsingGson",
            "value": 5277.367329364838,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonWritingBenchmark.writingJsonFromDictionaryUsingCustom",
            "value": 19434.917368904164,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonWritingBenchmark.writingJsonFromDictionaryUsingGson",
            "value": 8697.089357058201,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonWritingBenchmark.writingJsonFromModelUsingCustom",
            "value": 23388.715469731873,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonWritingBenchmark.writingJsonFromModelUsingGson",
            "value": 8852.120436475592,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ModelConversionBenchmark.denormalizeDictionary [size=5] ( {\"size\":\"5\"} )",
            "value": 6.842879301842343,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ModelConversionBenchmark.denormalizeDictionary [size=100] ( {\"size\":\"100\"} )",
            "value": 120.85964464857639,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ModelConversionBenchmark.normalizeModel [size=5] ( {\"size\":\"5\"} )",
            "value": 3.9671786790974286,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ModelConversionBenchmark.normalizeModel [size=100] ( {\"size\":\"100\"} )",
            "value": 74.70317557074713,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          }
        ]
      }
    ]
  }
}