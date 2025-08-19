package gg.mylittleplanet.skyblock.planet.points.source;

public record PointStats(int points, int count) {
    public static final PointStats EMPTY = new PointStats(0, 0);
}