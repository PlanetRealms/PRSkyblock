package gg.mylittleplanet.skyblock.planet.points.source.impl;

import gg.mylittleplanet.skyblock.planet.points.source.AbstractPlanetPointsSource;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsContext;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.PointStats;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public abstract class PlanetPointsPointStatsSource<K, C extends PlanetPointsContext>
        extends AbstractPlanetPointsSource<K, PointStats, C> {

    public PlanetPointsPointStatsSource(@NotNull PlanetPointsSourceType type) {
        this(type, new HashMap<>());
    }

    public PlanetPointsPointStatsSource(@NotNull PlanetPointsSourceType type, @NotNull Map<K, PointStats> stats) {
        super(type, stats);
    }

    @Override
    protected @NotNull PointStats getEmptyValue() {
        return PointStats.EMPTY;
    }

    @Override
    protected @NotNull PointStats updateValue(@NotNull PointStats oldVal, @NotNull C context) {
        return new PointStats(oldVal.points() + context.getPoints(), oldVal.count() + context.getCount());
    }

    @Override
    protected int extractPoints(@NotNull PointStats value) {
        return value.points();
    }

    @Override
    protected int extractCount(@NotNull PointStats value) {
        return value.count();
    }
}

