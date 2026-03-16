package gg.mylittleplanet.skyblock.planet.points.source;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@Getter
@RequiredArgsConstructor
public abstract class PlanetPointsContext {
    private final double points;
    private final double amplifiedPoints;
    private final int count;

    public abstract @NotNull PlanetPointsSourceType getSourceType();
}