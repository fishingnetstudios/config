window.BENCHMARK_DATA = {
  "lastUpdate": 1798400723054,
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
      },
      {
        "commit": {
          "author": {
            "email": "49699333+dependabot[bot]@users.noreply.github.com",
            "name": "dependabot[bot]",
            "username": "dependabot[bot]"
          },
          "committer": {
            "email": "noreply@github.com",
            "name": "GitHub",
            "username": "web-flow"
          },
          "distinct": true,
          "id": "4bccc42e6b51fd27914aa8dba49da2249e53f65d",
          "message": "build(deps-dev): bump org.apache.maven.plugins:maven-deploy-plugin (#41)\n\nBumps [org.apache.maven.plugins:maven-deploy-plugin](https://github.com/apache/maven-deploy-plugin) from 3.1.4 to 3.2.0.\n- [Release notes](https://github.com/apache/maven-deploy-plugin/releases)\n- [Commits](https://github.com/apache/maven-deploy-plugin/compare/maven-deploy-plugin-3.1.4...maven-deploy-plugin-3.2.0)\n\n---\nupdated-dependencies:\n- dependency-name: org.apache.maven.plugins:maven-deploy-plugin\n  dependency-version: 3.2.0\n  dependency-type: direct:development\n  update-type: version-update:semver-minor\n...\n\nSigned-off-by: dependabot[bot] <support@github.com>\nCo-authored-by: dependabot[bot] <49699333+dependabot[bot]@users.noreply.github.com>",
          "timestamp": "2026-12-22T22:19:11+07:00",
          "tree_id": "9970bec84f3eb4c995bbfbffdefab1009e9c177f",
          "url": "https://github.com/fishingnetstudios/config/commit/4bccc42e6b51fd27914aa8dba49da2249e53f65d"
        },
        "date": 1797952913295,
        "tool": "jmh",
        "benches": [
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.AdapterProviderBenchmark.useCacheableAdapter",
            "value": 2132.229018815015,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.AdapterProviderBenchmark.useIndexedAdapter",
            "value": 2298.331092393421,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.AdapterProviderBenchmark.useSimpleAdapter",
            "value": 2641.0397843290043,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ConfigDocBenchmark.exportJson",
            "value": 57.08121959255783,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonParsingBenchmark.parsingJsonToDictionaryUsingCustom",
            "value": 10321.625569804371,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonParsingBenchmark.parsingJsonToDictionaryUsingGson",
            "value": 2327.580892985585,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonParsingBenchmark.parsingJsonToModelUsingCustom",
            "value": 14066.393338072248,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonParsingBenchmark.parsingJsonToModelUsingGson",
            "value": 2759.1340519267756,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonWritingBenchmark.writingJsonFromDictionaryUsingCustom",
            "value": 11204.901178155891,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonWritingBenchmark.writingJsonFromDictionaryUsingGson",
            "value": 5180.344683554712,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonWritingBenchmark.writingJsonFromModelUsingCustom",
            "value": 13380.940685972531,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonWritingBenchmark.writingJsonFromModelUsingGson",
            "value": 5338.020677102332,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ModelConversionBenchmark.denormalizeDictionary [size=5] ( {\"size\":\"5\"} )",
            "value": 3.651135439455512,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ModelConversionBenchmark.denormalizeDictionary [size=100] ( {\"size\":\"100\"} )",
            "value": 65.41201161207593,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ModelConversionBenchmark.normalizeModel [size=5] ( {\"size\":\"5\"} )",
            "value": 2.2799414232500324,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ModelConversionBenchmark.normalizeModel [size=100] ( {\"size\":\"100\"} )",
            "value": 45.44772679617991,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          }
        ]
      },
      {
        "commit": {
          "author": {
            "email": "49699333+dependabot[bot]@users.noreply.github.com",
            "name": "dependabot[bot]",
            "username": "dependabot[bot]"
          },
          "committer": {
            "email": "noreply@github.com",
            "name": "GitHub",
            "username": "web-flow"
          },
          "distinct": true,
          "id": "d4ad992cfcb1018bea1e9fc262a196a4aa2f81a5",
          "message": "build(deps-dev): bump org.apache.maven.plugins:maven-source-plugin (#40)\n\nBumps [org.apache.maven.plugins:maven-source-plugin](https://github.com/apache/maven-source-plugin) from 3.3.1 to 3.4.0.\n- [Release notes](https://github.com/apache/maven-source-plugin/releases)\n- [Commits](https://github.com/apache/maven-source-plugin/compare/maven-source-plugin-3.3.1...maven-source-plugin-3.4.0)\n\n---\nupdated-dependencies:\n- dependency-name: org.apache.maven.plugins:maven-source-plugin\n  dependency-version: 3.4.0\n  dependency-type: direct:development\n  update-type: version-update:semver-minor\n...\n\nSigned-off-by: dependabot[bot] <support@github.com>\nCo-authored-by: dependabot[bot] <49699333+dependabot[bot]@users.noreply.github.com>",
          "timestamp": "2026-12-22T22:19:27+07:00",
          "tree_id": "885f6e9b6b7cb34d632da7e30579322fec630fd8",
          "url": "https://github.com/fishingnetstudios/config/commit/d4ad992cfcb1018bea1e9fc262a196a4aa2f81a5"
        },
        "date": 1797953097596,
        "tool": "jmh",
        "benches": [
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.AdapterProviderBenchmark.useCacheableAdapter",
            "value": 3958.189455156361,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.AdapterProviderBenchmark.useIndexedAdapter",
            "value": 5347.856591532037,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.AdapterProviderBenchmark.useSimpleAdapter",
            "value": 5649.902039041372,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ConfigDocBenchmark.exportJson",
            "value": 56.21427590809226,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonParsingBenchmark.parsingJsonToDictionaryUsingCustom",
            "value": 9472.148624405694,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonParsingBenchmark.parsingJsonToDictionaryUsingGson",
            "value": 4551.295450479577,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonParsingBenchmark.parsingJsonToModelUsingCustom",
            "value": 15761.878781231222,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonParsingBenchmark.parsingJsonToModelUsingGson",
            "value": 5053.913726599576,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonWritingBenchmark.writingJsonFromDictionaryUsingCustom",
            "value": 9702.254251121722,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonWritingBenchmark.writingJsonFromDictionaryUsingGson",
            "value": 5888.734817879045,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonWritingBenchmark.writingJsonFromModelUsingCustom",
            "value": 14154.068812665733,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonWritingBenchmark.writingJsonFromModelUsingGson",
            "value": 6013.465131267151,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ModelConversionBenchmark.denormalizeDictionary [size=5] ( {\"size\":\"5\"} )",
            "value": 6.681369556500163,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ModelConversionBenchmark.denormalizeDictionary [size=100] ( {\"size\":\"100\"} )",
            "value": 127.03995184964656,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ModelConversionBenchmark.normalizeModel [size=5] ( {\"size\":\"5\"} )",
            "value": 4.2489749150480005,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ModelConversionBenchmark.normalizeModel [size=100] ( {\"size\":\"100\"} )",
            "value": 75.33274907049733,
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
          "id": "4c7a48b9a394d15da5d50a701e2f1ee711e439d0",
          "message": "Merge branch 'main' of https://github.com/fishingnetstudios/config",
          "timestamp": "2026-12-28T02:39:58+07:00",
          "tree_id": "d8a306c6627a45f4daf278d7c0c825cfc96165c8",
          "url": "https://github.com/fishingnetstudios/config/commit/4c7a48b9a394d15da5d50a701e2f1ee711e439d0"
        },
        "date": 1798400722459,
        "tool": "jmh",
        "benches": [
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.AdapterProviderBenchmark.useCacheableAdapter",
            "value": 2291.405532674129,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.AdapterProviderBenchmark.useIndexedAdapter",
            "value": 3425.942685614925,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.AdapterProviderBenchmark.useSimpleAdapter",
            "value": 2826.626125460055,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ConfigDocBenchmark.exportJson",
            "value": 76.71518550262194,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonParsingBenchmark.parsingJsonToDictionaryUsingCustom",
            "value": 15443.407018509819,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonParsingBenchmark.parsingJsonToDictionaryUsingGson",
            "value": 3540.910218418646,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonParsingBenchmark.parsingJsonToModelUsingCustom",
            "value": 19373.93487960034,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonParsingBenchmark.parsingJsonToModelUsingGson",
            "value": 3348.867179794658,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonWritingBenchmark.writingJsonFromDictionaryUsingCustom",
            "value": 15390.004002832226,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonWritingBenchmark.writingJsonFromDictionaryUsingGson",
            "value": 6336.961634323039,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonWritingBenchmark.writingJsonFromModelUsingCustom",
            "value": 18929.897117590186,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.JsonWritingBenchmark.writingJsonFromModelUsingGson",
            "value": 6547.264144861458,
            "unit": "ns/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ModelConversionBenchmark.denormalizeDictionary [size=5] ( {\"size\":\"5\"} )",
            "value": 3.9636234223280318,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ModelConversionBenchmark.denormalizeDictionary [size=100] ( {\"size\":\"100\"} )",
            "value": 72.65907744747557,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ModelConversionBenchmark.normalizeModel [size=5] ( {\"size\":\"5\"} )",
            "value": 3.2081248630079173,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          },
          {
            "name": "io.github.fishingnetstudios.config.benchmark.execution.ModelConversionBenchmark.normalizeModel [size=100] ( {\"size\":\"100\"} )",
            "value": 57.031826614895046,
            "unit": "us/op",
            "extra": "iterations: 5\nforks: 1\nthreads: 1"
          }
        ]
      }
    ]
  }
}