package gg.mylittleplanet.skyblock.planet.points.source.player;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.skyblock.planet.points.source.PointStats;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

@Entity
@Getter
@NoArgsConstructor
@ToString(callSuper = true)
public class PlayerPointStats extends PointStats {
    public static final PlayerPointStats EMPTY = new PlayerPointStats(new HashMap<>(), new HashMap<>());
    // needs to be String and not UUID for morphia
    // https://stackoverflow.com/questions/67849754/mongodb-mapk-v-codec-maps-must-have-string-keys-fix/
    private HashMap<@NotNull String, @NotNull Float> pointsFromSources;
    // needs to be String and not UUID for morphia
    // https://stackoverflow.com/questions/67849754/mongodb-mapk-v-codec-m
    private HashMap<@NotNull String, @NotNull Integer> countsFromSources;

    public PlayerPointStats(@NotNull HashMap<@NotNull String, @NotNull Float> pointsFromSources,
                            @NotNull HashMap<@NotNull String, @NotNull Integer> countsFromSources) {
        super(getSumFromFloatMap(pointsFromSources), getSumFromMap(countsFromSources));
        this.pointsFromSources = pointsFromSources;
        this.countsFromSources = countsFromSources;
    }

    private static int getSumFromMap(HashMap<String, Integer> map) {
        return map.values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    private static float getSumFromFloatMap(HashMap<String, Float> map) {
        return (float) map.values().stream()
                .mapToDouble(Float::floatValue)
                .sum();
    }

    @Override
    public int getCount() {
        return getSumFromMap(this.countsFromSources);
    }

    @Override
    public float getPoints() {
        return getSumFromFloatMap(this.pointsFromSources);
    }
}