package com.planetrealms.skyblock.benchmark;

import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.LeaderboardLoadContext;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.infra.Blackhole;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
public class LeaderboardRankingBenchmark {
    @Param({"10000", "100000", "250000"})
    public int playerCount;

    @Param({"1"})
    public int playersPerPlanet;

    private AbstractLeaderboard playerLeaderboard;
    private List<AbstractLeaderboard> allLeaderboards;
    private LeaderboardEntry lookupEntry;
    private LeaderboardLoadContext context;

    @Setup
    public void setup() {
        final List<LeaderboardEntry> players = generateEntries(this.playerCount, 1);
        final List<LeaderboardEntry> planets = generateEntries(this.playerCount / this.playersPerPlanet, 2);

        this.playerLeaderboard = createLeaderboard(players);
        this.allLeaderboards = new ArrayList<>(7);
        this.allLeaderboards.add(this.playerLeaderboard);
        this.allLeaderboards.add(createLeaderboard(players));
        for (int i = 0; i < 5; i++)
            this.allLeaderboards.add(createLeaderboard(planets));

        this.context = new LeaderboardLoadContext(List.of(), List.of());
        for (AbstractLeaderboard leaderboard : this.allLeaderboards)
            leaderboard.reload(this.context);

        this.lookupEntry = players.get(players.size() / 2);
    }

    @Benchmark
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    public void rebuildPlayerRanking(Blackhole blackhole) {
        this.playerLeaderboard.reload(this.context);
        blackhole.consume(this.playerLeaderboard.getEntries());
    }

    @Benchmark
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    public void rebuildAllSevenRankings(Blackhole blackhole) {
        for (AbstractLeaderboard leaderboard : this.allLeaderboards)
            leaderboard.reload(this.context);
        blackhole.consume(this.allLeaderboards.getLast().getEntries());
    }

    @Benchmark
    @OutputTimeUnit(TimeUnit.NANOSECONDS)
    public int lookupPlayerPosition() {
        return this.playerLeaderboard.getIndex(this.lookupEntry);
    }

    @Benchmark
    @OutputTimeUnit(TimeUnit.NANOSECONDS)
    public List<LeaderboardEntry> readTopTen() {
        return this.playerLeaderboard.getTopEntries(10);
    }

    private static AbstractLeaderboard createLeaderboard(List<LeaderboardEntry> entries) {
        return new AbstractLeaderboard() {
            @Override
            public String getLeaderboardName() {
                return "BENCHMARK";
            }

            @Override
            protected List<LeaderboardEntry> loadAction(LeaderboardLoadContext context) {
                return entries;
            }

            @Override
            public @Nullable LeaderboardEntry getEntry(Player player) {
                return null;
            }
        };
    }

    private static List<LeaderboardEntry> generateEntries(int count, long seed) {
        final SplittableRandom random = new SplittableRandom(seed);
        final List<LeaderboardEntry> entries = new ArrayList<>(count);
        for (int index = 0; index < count; index++)
            entries.add(new LeaderboardEntry(
                    new UUID(seed, index + 1),
                    random.nextDouble(1_000_000)
            ));
        return List.copyOf(entries);
    }
}
