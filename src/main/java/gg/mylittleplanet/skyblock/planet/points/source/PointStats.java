package gg.mylittleplanet.skyblock.planet.points.source;

import gg.mylittleplanet.morphia.annotations.Entity;

@Entity
public record PointStats(int points, int count) {
    public static final PointStats EMPTY = new PointStats(0, 0);
}