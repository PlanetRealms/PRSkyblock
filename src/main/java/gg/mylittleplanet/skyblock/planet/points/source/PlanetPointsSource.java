package gg.mylittleplanet.skyblock.planet.points.source;

import org.jetbrains.annotations.NotNull;

public abstract class PlanetPointsSource<T extends  PlanetPointsContext> {
    public abstract int getTotalPoints();
    public abstract void addPoints(@NotNull T context);
}