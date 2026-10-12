package com.planetrealms.skyblock.planet.border;

import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

import java.util.BitSet;
import java.util.Set;

/**
 * Immutable union of unlocked X/Z columns, spanning the full world height.
 *
 * <p>Containment is a constant-time bitset lookup. Only exposed edges are
 * turned into visual segments, and that work happens once per region unlock.</p>
 */
public final class PlanetBorder {
    private static final int MAX_AREA = 4_000_000;

    private final @NotNull Set<Long> cells;
    private final int originX;
    private final int originZ;
    private final int width;
    private final int height;
    private final @NotNull BitSet occupied;
    private final @NotNull PlanetBorderOutline outline;

    private PlanetBorder(@NotNull Set<Long> columns) {
        if (columns.isEmpty())
            throw new IllegalArgumentException("Planet must have at least one unlocked column");

        this.cells = Set.copyOf(columns);

        int minX = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;

        for (final long column : this.cells) {
            final int x = x(column);
            final int z = z(column);
            minX = Math.min(minX, x);
            minZ = Math.min(minZ, z);
            maxX = Math.max(maxX, x);
            maxZ = Math.max(maxZ, z);
        }

        final long rangeX = (long) maxX - minX + 1;
        final long rangeZ = (long) maxZ - minZ + 1;
        if (rangeX <= 0 || rangeZ <= 0 || rangeX > Integer.MAX_VALUE
                || rangeZ > Integer.MAX_VALUE || rangeX * rangeZ > MAX_AREA)
            throw new IllegalArgumentException("Planet region area exceeds the supported X/Z range");

        this.originX = minX;
        this.originZ = minZ;
        this.width = (int) rangeX;
        this.height = (int) rangeZ;
        this.occupied = new BitSet(this.width * this.height);

        for (final long column : this.cells)
            this.occupied.set(this.index(x(column), z(column)));

        this.outline = new PlanetBorderOutline(this);
    }

    public static @NotNull PlanetBorder fromCells(@NotNull Set<Long> columns) {
        return new PlanetBorder(columns);
    }

    /** Only the editor defines source polygons; the server stores filled columns. */
    public @NotNull Set<Long> cells() {
        return this.cells;
    }

    public @NotNull PlanetBorderOutline outline() {
        return this.outline;
    }

    public boolean contains(int x, int z) {
        final int index = this.index(x, z);
        return index >= 0 && this.occupied.get(index);
    }

    public boolean contains(double x, double z) {
        return Double.isFinite(x) && Double.isFinite(z)
                && x >= Integer.MIN_VALUE && x < (double) Integer.MAX_VALUE + 1
                && z >= Integer.MIN_VALUE && z < (double) Integer.MAX_VALUE + 1
                && this.contains((int) Math.floor(x), (int) Math.floor(z));
    }

    public boolean contains(@NotNull Location location) {
        return this.contains(location.getBlockX(), location.getBlockZ());
    }

    public boolean isBorder(int x, int z) {
        return this.contains(x, z)
                && (!this.contains(x + 1, z) || !this.contains(x - 1, z)
                    || !this.contains(x, z + 1) || !this.contains(x, z - 1));
    }

    private int index(int x, int z) {
        final long dx = (long) x - this.originX;
        final long dz = (long) z - this.originZ;

        if (dx < 0 || dz < 0 || dx >= this.width || dz >= this.height)
            return -1;

        return (int) (dz * this.width + dx);
    }

    public static long key(int x, int z) {
        return ((long) x << 32) | (z & 0xffffffffL);
    }

    public static int x(long key) {
        return (int) (key >> 32);
    }

    public static int z(long key) {
        return (int) key;
    }
}
