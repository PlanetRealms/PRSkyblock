package com.planetrealms.skyblock.planet.border;

import lombok.Getter;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.AbstractSet;
import java.util.BitSet;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * Immutable union of unlocked X/Z columns, spanning the full world height.
 *
 * <p>Containment is a constant-time bitset lookup. Only exposed edges are
 * turned into visual segments, and that work happens once per region unlock.</p>
 */
@NotNullByDefault
public final class PlanetBorder {
    private static final int MAX_AREA = 4_000_000;

    @Getter
    private final Set<Long> cells;

    private final int originX;
    private final int originZ;
    private final int width;
    private final int height;
    private final BitSet occupied;
    @Getter
    private final PlanetBorderOutline outline;

    private PlanetBorder(int originX, int originZ, int width, int height, BitSet occupied) {
        this.originX = originX;
        this.originZ = originZ;
        this.width = width;
        this.height = height;
        this.occupied = occupied;

        // The bitset already owns the immutable cell snapshot. Expose it as a
        // read-only set without allocating and hashing another Long per column.
        final int size = occupied.cardinality();
        this.cells = Collections.unmodifiableSet(new AbstractSet<>() {
            @Override
            public int size() {
                return size;
            }

            @Override
            public boolean contains(Object value) {
                return value instanceof Long column && PlanetBorder.this.contains(x(column), z(column));
            }

            @Override
            public Iterator<Long> iterator() {
                return new Iterator<>() {
                    private int next = occupied.nextSetBit(0);

                    @Override
                    public boolean hasNext() {
                        return this.next >= 0;
                    }

                    @Override
                    public Long next() {
                        if (this.next < 0)
                            throw new NoSuchElementException();

                        final int index = this.next;
                        this.next = occupied.nextSetBit(index + 1);
                        return key(originX + index % width, originZ + index / width);
                    }
                };
            }
        });
        this.outline = new PlanetBorderOutline(this);
    }

    private static int area(long width, long height) {
        if (width <= 0 || height <= 0
                || width > Integer.MAX_VALUE || height > Integer.MAX_VALUE
                || width * height > MAX_AREA
        )
            throw new IllegalArgumentException("Planet region area exceeds the supported X/Z range");
        
        return (int) (width * height);
    }

    public static PlanetBorder fromCells(Set<Long> columns) {
        if (columns.isEmpty())
            throw new IllegalArgumentException("Planet must have at least one unlocked column");

        int minX = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;

        for (final long column : columns) {
            final int x = x(column);
            final int z = z(column);
            minX = Math.min(minX, x);
            minZ = Math.min(minZ, z);
            maxX = Math.max(maxX, x);
            maxZ = Math.max(maxZ, z);
        }

        final int size = area((long) maxX - minX + 1, (long) maxZ - minZ + 1);
        final int width = (int) ((long) maxX - minX + 1);
        final int height = (int) ((long) maxZ - minZ + 1);
        final BitSet occupied = new BitSet(size);
        for (final long column : columns)
            occupied.set((int) (((long) z(column) - minZ) * width + (long) x(column) - minX));

        return new PlanetBorder(minX, minZ, width, height, occupied);
    }

    /**
     * Union prevalidated, immutable region masks without constructing a huge
     * boxed-Long HashSet. Copy contiguous row runs into the destination bitset,
     * so solid rectangular regions are merged in O(height) operations.
     */
    public static PlanetBorder fromRegions(Collection<PlanetBorder> regions) {
        if (regions.isEmpty())
            throw new IllegalArgumentException("Planet must have at least one unlocked region");
        if (regions.size() == 1)
            return regions.iterator().next();

        long minX = Long.MAX_VALUE;
        long minZ = Long.MAX_VALUE;
        long maxX = Long.MIN_VALUE;
        long maxZ = Long.MIN_VALUE;
        for (final PlanetBorder region : regions) {
            minX = Math.min(minX, region.originX);
            minZ = Math.min(minZ, region.originZ);
            maxX = Math.max(maxX, (long) region.originX + region.width - 1);
            maxZ = Math.max(maxZ, (long) region.originZ + region.height - 1);
        }

        final int size = area(maxX - minX + 1, maxZ - minZ + 1);
        final int width = (int) (maxX - minX + 1);
        final int height = (int) (maxZ - minZ + 1);
        final BitSet occupied = new BitSet(size);

        for (final PlanetBorder region : regions) {
            final long dx = (long) region.originX - minX;
            final long dz = (long) region.originZ - minZ;
            for (int row = 0; row < region.height; row++) {
                final int rowStart = row * region.width;
                final int rowEnd = rowStart + region.width;
                int first = region.occupied.nextSetBit(rowStart);
                
                while (first >= 0 && first < rowEnd) {
                    final int last = Math.min(region.occupied.nextClearBit(first), rowEnd);
                    final int destination = (int) (((row + dz) * width) + dx + first - rowStart);
                    occupied.set(destination, destination + last - first);
                    first = region.occupied.nextSetBit(last);
                }
            }
        }

        return new PlanetBorder((int) minX, (int) minZ, width, height, occupied);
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

    public boolean contains(Location location) {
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
