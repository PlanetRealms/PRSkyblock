package gg.mylittleplanet.skyblock.planet.points.source.player;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.skyblock.planet.points.source.PointStats;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor
public class PlayerPointStats extends PointStats {
    public static final PlayerPointStats EMPTY = new PlayerPointStats(new HashMap<>(), new HashMap<>());
    private HashMap<@NotNull UUID, @NotNull Integer> pointsFromSources;
    private HashMap<@NotNull UUID, @NotNull Integer> countsFromSources;

    public PlayerPointStats(@NotNull HashMap<@NotNull UUID, @NotNull Integer> pointsFromSources,
                            @NotNull HashMap<@NotNull UUID, @NotNull Integer> countsFromSources) {
        super(getPointsFromSource(pointsFromSources), getCountFromSource(countsFromSources));
        this.pointsFromSources = pointsFromSources;
        this.countsFromSources = countsFromSources;
    }

    private static int getCountFromSource(HashMap<UUID, Integer> countsFromSources) {
        return countsFromSources.values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    private static int getPointsFromSource(HashMap<UUID, Integer> pointsFromSources) {
        return pointsFromSources.values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    @Override
    public int getCount() {
        return getCountFromSource(this.countsFromSources);
    }

    @Override
    public int getPoints() {
        return getPointsFromSource(this.pointsFromSources);
    }
}