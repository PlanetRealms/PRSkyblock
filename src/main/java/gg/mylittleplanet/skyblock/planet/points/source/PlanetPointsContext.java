package gg.mylittleplanet.skyblock.planet.points.source;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@Getter
@RequiredArgsConstructor
public abstract class PlanetPointsContext {
    private final double points;
    private final int count;

    /**
     * Gets the source type of this context. Used for the adapter.
     * @return Source type
     */
    public abstract @NotNull PlanetPointsSourceType getSourceType();
}