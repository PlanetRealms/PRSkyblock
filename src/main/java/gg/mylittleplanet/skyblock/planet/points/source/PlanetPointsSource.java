package gg.mylittleplanet.skyblock.planet.points.source;

import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
@Getter
public abstract class PlanetPointsSource<T extends PlanetPointsContext> {
    private final @NotNull PlanetPointsSourceType type;

    public abstract int getTotalPoints();
    public abstract void addPoints(@NotNull PlanetData data, @NotNull T context);
}