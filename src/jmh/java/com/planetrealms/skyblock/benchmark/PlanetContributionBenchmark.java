package com.planetrealms.skyblock.benchmark;

import com.planetrealms.skyblock.planet.points.PlanetPoints;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.points.source.player.PlanetPlayerPointsSkillSource;
import com.planetrealms.skyblock.planet.points.source.player.PlayerPointStats;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
public class PlanetContributionBenchmark {
    @Param({"5", "50"})
    public int membersPerPlanet;

    @Param({"10"})
    public int subtypesPerSkill;

    private PlanetPoints points;
    private Set<UUID> members;

    @Setup
    @SuppressWarnings("unchecked")
    public void setup() {
        this.points = new PlanetPoints();
        final Set<UUID> memberIds = new HashSet<>();
        for (int index = 0; index < this.membersPerPlanet; index++)
            memberIds.add(new UUID(1, index + 1));
        this.members = Set.copyOf(memberIds);

        for (PlanetPointsSourceType type : PlanetPointsSourceType.values()) {
            final var source = (PlanetPlayerPointsSkillSource<String, ?>) this.points.getSource(type);
            for (int index = 0; index < this.subtypesPerSkill; index++) {
                final HashMap<String, Float> earned = new HashMap<>();
                final HashMap<String, Integer> counts = new HashMap<>();
                for (UUID memberId : this.members) {
                    earned.put(memberId.toString(), (float) index + 1);
                    counts.put(memberId.toString(), 1);
                }

                source.getStatsMap().put("type-" + index, new PlayerPointStats(earned, counts));
            }
        }
    }

    @Benchmark
    public Object aggregateAllSkills() {
        return this.points.getPlayerContributions(this.members, null);
    }

    @Benchmark
    public Object aggregateMining() {
        return this.points.getPlayerContributions(this.members, PlanetSkillType.MINING);
    }
}
