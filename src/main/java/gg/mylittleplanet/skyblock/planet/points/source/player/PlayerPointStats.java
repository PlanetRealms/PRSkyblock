package gg.mylittleplanet.skyblock.planet.points.source.player;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.skyblock.planet.points.source.PointStats;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

@Entity
@Getter
@NoArgsConstructor
public class PlayerPointStats extends PointStats {
    public static final PlayerPointStats EMPTY = new PlayerPointStats(new HashMap<>(), new HashMap<>());
    private HashMap<@NotNull String, @NotNull Integer> pointsFromSources;
    private HashMap<@NotNull String, @NotNull Integer> countsFromSources;

    public PlayerPointStats(@NotNull HashMap<@NotNull String, @NotNull Integer> pointsFromSources,
                            @NotNull HashMap<@NotNull String, @NotNull Integer> countsFromSources) {
        super(getPointsFromSource(pointsFromSources), getCountFromSource(countsFromSources));
        this.pointsFromSources = pointsFromSources;
        this.countsFromSources = countsFromSources;
    }

    private static int getCountFromSource(HashMap<String, Integer> countsFromSources) {
        if (countsFromSources == null) return 0;
        return countsFromSources.values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    private static int getPointsFromSource(HashMap<String, Integer> pointsFromSources) {
        if (pointsFromSources == null) return 0;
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