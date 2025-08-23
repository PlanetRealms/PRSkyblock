package gg.mylittleplanet.skyblock.planet.points.source;

import gg.mylittleplanet.morphia.annotations.Entity;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Entity
@Getter
@RequiredArgsConstructor
public class PointStats {
    public static final PointStats EMPTY = new PointStats(0, 0);
    private final int points;
    private final int count;
}