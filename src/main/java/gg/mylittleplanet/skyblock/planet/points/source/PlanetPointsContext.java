package gg.mylittleplanet.skyblock.planet.points.source;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public abstract class PlanetPointsContext {
    private final double points;
    private final int count;
}