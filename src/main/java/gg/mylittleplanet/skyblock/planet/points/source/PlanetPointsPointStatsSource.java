package gg.mylittleplanet.skyblock.planet.points.source;

import lombok.ToString;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

@ToString(callSuper = true)
public abstract class PlanetPointsPointStatsSource<K, V extends PointStats, C extends PlanetPointsContext>
        extends AbstractPlanetPointsSource<K, V, C> {

    public PlanetPointsPointStatsSource(@NotNull PlanetPointsSourceType type,
                                        @NotNull Map<@NotNull K, @NotNull V> stats) {
        super(type, stats);
    }

    @Override
    protected double extractPoints(@NotNull PointStats value) {
        return value.getPoints();
    }

    @Override
    protected int extractCount(@NotNull PointStats value) {
        return value.getCount();
    }
}

