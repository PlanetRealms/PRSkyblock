package gg.mylittleplanet.skyblock.planet.points.source;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
@Getter
public abstract class PlanetPointsSource<T extends  PlanetPointsContext> {
    private final @NotNull PlanetPointsSourceType type;

    public abstract int getTotalPoints();
    public abstract void addPoints(@NotNull T context);
}