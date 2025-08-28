package gg.mylittleplanet.skyblock.planet.points.source.player;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.skyblock.planet.points.source.PointStats;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

@Entity
@Getter
public class PlayerPointStats extends PointStats {
    public static final PlayerPointStats EMPTY = new PlayerPointStats(new HashMap<>(), new HashMap<>());
    // needs to be String and not UUID for morphia
    // https://stackoverflow.com/questions/67849754/mongodb-mapk-v-codec-maps-must-have-string-keys-fix/
    private HashMap<@NotNull String, @NotNull Integer> pointsFromSources;
    // needs to be String and not UUID for morphia
    // https://stackoverflow.com/questions/67849754/mongodb-mapk-v-codec-m
    private HashMap<@NotNull String, @NotNull Integer> countsFromSources;

    public PlayerPointStats(@NotNull HashMap<@NotNull String, @NotNull Integer> pointsFromSources,
                            @NotNull HashMap<@NotNull String, @NotNull Integer> countsFromSources) {
        super(getSumFromMap(pointsFromSources), getSumFromMap(countsFromSources));
        this.pointsFromSources = pointsFromSources;
        this.countsFromSources = countsFromSources;
    }

    public PlayerPointStats() {
        this(new HashMap<>(), new HashMap<>());
    }

    private static int getSumFromMap(HashMap<String, Integer> map) {
        return map.values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    @Override
    public int getCount() {
        return getSumFromMap(this.countsFromSources);
    }

    @Override
    public int getPoints() {
        return getSumFromMap(this.pointsFromSources);
    }
}