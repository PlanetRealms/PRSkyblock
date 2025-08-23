package gg.mylittleplanet.skyblock.planet.points.source.player;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.skyblock.planet.points.source.PointStats;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.UUID;

@Entity
@Getter
public class PlayerPointStats extends PointStats {
    public static final PlayerPointStats EMPTY = new PlayerPointStats(0, new HashMap<>());
    private final @NotNull HashMap<@NotNull UUID, @NotNull Integer> countsFromSources;

    public PlayerPointStats(int points, @NotNull HashMap<@NotNull UUID, @NotNull Integer> countsFromSources) {
        super(points, getCountFromSource(countsFromSources));
        this.countsFromSources = countsFromSources;
    }

    private static int getCountFromSource(HashMap<UUID, Integer> countsFromSources) {
        return countsFromSources.values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    @Override
    public int getCount() {
        return getCountFromSource(this.countsFromSources);
    }
}