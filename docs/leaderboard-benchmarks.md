# Leaderboard performance benchmarks

Use **JMH** for JVM ranking/snapshot CPU and allocations. Use the separate **read-only MongoDB probe** to measure projection latency and document volume against a representative staging database. Neither task is included in `build`, `test`, or the production Shadow jar.

## 1. CPU, sorting and allocation (JMH)

Requires the project's Java 25 toolchain and normal build dependencies.

```bash
./gradlew benchmarkLeaderboards
```

The default JMH run measures three dataset sizes (10k, 100k, 250k players), using two player rankings and five planet rankings. By default there is **one planet per player**, a deliberately heavy scenario. Set `-p playersPerPlanet=5` to test a smaller planet population. Synthetic UUIDs and randomized scores are deterministic. It benchmarks the **real `AbstractLeaderboard.reload()` implementation**, not a reimplementation:

| Benchmark | Measures |
| --- | --- |
| `rebuildAllSevenRankings` | Seven sorting + index-building + immutable-snapshot publications |
| `rebuildPlayerRanking` | One player ranking rebuild |
| `lookupPlayerPosition` | UUID-to-rank lookup from a published snapshot |
| `readTopTen` | Cached top-10 read |

JMH runs in a forked JVM with warmup, multiple measurement iterations and the GC profiler (`-prof gc`). In particular, inspect `gc.alloc.rate.norm` for bytes allocated per refresh, alongside average time and error bounds.

To focus on 100k players or adjust measurement time, override JMH arguments:

```bash
./gradlew benchmarkLeaderboards -PbenchmarkArgs="-p playerCount=100000 -wi 3 -i 5 -w 3s -r 5s -f 1 -prof gc"
```

### Planet member-contribution work

The full planet leaderboard refresh also computes contributions from each planet's nested point statistics. Benchmark that production method separately:

```bash
./gradlew benchmarkPlanetContributions
```

This measures `PlanetPoints.getPlayerContributions()` for 5 and 50 member planets, with 10 source subtypes per skill. Both overall and Mining-specific aggregation are covered. These are per-planet microbenchmarks (not complete 100k-planet runs); they help identify whether contribution aggregation dominates the cost of building the planet leaderboard entries.

The synthetic fixture **starts with fully materialized `LeaderboardEntry` objects**. It measures ranking and snapshot construction, **not** database I/O, Morphia object decoding, planet member-contribution aggregation, or hologram rendering. The default 1:1 planet/player ratio is a deliberately heavy test case, not a claim about production data.

## 2. MongoDB read throughput and volume

Use a representative **staging database or read replica**. The probe is read-only but scans every document twice for warmup and once per measurement round, potentially causing substantial network and database load. **Do not point it at production without a deliberate load-test window.** No credentials are logged.

```bash
export PR_BENCH_MONGO_URI='mongodb://localhost:27017'
export PR_BENCH_MONGO_DATABASE='your_staging_database'
export PR_BENCH_ITERATIONS=5
./gradlew probeLeaderboardMongo
```

The probe uses the MongoDB synchronous driver on the same collections/projection fields as production:

- `players`: `currencies`, `totalPlayTimeMillis`, `playerName`
- `planets`: `points`, `members`

It reports documents scanned and the median/p95 wall-clock time separately for players and planets. It does not modify either collection.

**Important limitation:** It decodes documents into raw BSON `Document` objects, whereas the server uses **Morphia and real `PRPlayer`/`PlanetData` objects**. Thus these are *projection read* timings, **not** exact production end-to-end refresh timings. Actual costs will include Morphia mapping, the five member-contribution aggregations, JVM allocations, and hologram refresh.

## Interpreting results

Compare the results with the 30-second refresh interval:

- **Ranking CPU:** the `rebuildAllSevenRankings` JMH result should be comfortably shorter than the interval, with controlled allocations. This is a component measurement only.
- **Database reads:** consider the player and planet p95 values together, plus server-side MongoDB CPU/I/O. Multiple Paper server instances independently issuing the same projections can multiply the load.
- **Actual refresh:** profile `LeaderboardManager.reloadRankings()` in the running Paper server against staging-sized data to measure the complete path. Observe the p95 duration, heap use and GC pauses under concurrent gameplay. Don't use the sum of JMH and raw Mongo times as a guaranteed end-to-end number.
- **Data freshness:** rankings reflect the last persisted database state and are refreshed every 30 seconds; persistence cadence can add further delay.

There is deliberately **no fixed pass/fail assertion** based on wall-clock timing: timings depend on CPU, JVM settings, disk, MongoDB deployment and concurrent load. Store benchmark results alongside the environment details (CPU, heap, Java version, database size, index state and number of Paper instances) before deciding whether to optimize or change refresh frequency.
