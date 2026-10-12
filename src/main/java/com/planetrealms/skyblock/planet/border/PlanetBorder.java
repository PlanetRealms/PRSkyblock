package com.planetrealms.skyblock.planet.border;

import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * An immutable set of owned X/Z columns and its exposed boundary.
 *
 * <p>Configured region outlines are validated and flood-filled once. The
 * combined planet border is rebuilt only when its unlocked regions change.
 * Both containment and block permissions use exact columns; only the display
 * segments are simplified.</p>
 */
public final class PlanetBorder {
    private static final int MAX_AREA = 4_000_000;

    private final @NotNull List<BlockPosition> blocks;
    private final @NotNull Set<Long> cells;
    private final int originX;
    private final int originZ;
    private final int width;
    private final int height;
    private final @NotNull BitSet occupied;
    private final @NotNull PlanetBorderOutline outline;

    /** Import a cardinally connected, one-column-thick closed region outline. */
    public PlanetBorder(@NotNull List<BlockPosition> blocks) {
        this(fill(blocks), List.copyOf(blocks));
    }

    /** Merge owned columns from all unlocked regions, including any enclosed holes. */
    public static @NotNull PlanetBorder fromCells(@NotNull Set<Long> cells) {
        return new PlanetBorder(cells, List.of());
    }

    private PlanetBorder(@NotNull Set<Long> owned, @NotNull List<BlockPosition> blocks) {
        if (owned.isEmpty()) throw new IllegalArgumentException("Planet border is empty");

        this.blocks = blocks;
        this.cells = Set.copyOf(owned);
        int minX = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
        for (final long cell : owned) {
            final int x = x(cell), z = z(cell);
            minX = Math.min(minX, x);
            minZ = Math.min(minZ, z);
            maxX = Math.max(maxX, x);
            maxZ = Math.max(maxZ, z);
        }
        this.originX = minX;
        this.originZ = minZ;
        this.width = checkedSize((long) maxX - minX + 1, (long) maxZ - minZ + 1);
        this.height = maxZ - minZ + 1;
        this.occupied = new BitSet(this.width * this.height);
        for (final long cell : owned)
            this.occupied.set(this.index(x(cell), z(cell)));
        this.outline = new PlanetBorderOutline(this);
    }

    private static int checkedSize(long width, long height) {
        if (width <= 0 || height <= 0 || width * height > MAX_AREA
                || width > Integer.MAX_VALUE || height > Integer.MAX_VALUE)
            throw new IllegalArgumentException("Planet regions exceed the supported X/Z area");
        return (int) width;
    }

    /**
     * Validate and fill a region perimeter. The perimeter columns belong to
     * that region; neighboring regions must not share the same column.
     */
    private static @NotNull Set<Long> fill(@NotNull List<BlockPosition> outline) {
        if (outline.isEmpty())
            throw new IllegalArgumentException("Region needs a closed outline");

        final Set<Long> edges = new HashSet<>();
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;
        for (final BlockPosition position : outline) {
            if (!edges.add(key(position.x(), position.z())))
                throw new IllegalArgumentException("Duplicate border block: " + position);
            minX = Math.min(minX, position.x());
            maxX = Math.max(maxX, position.x());
            minZ = Math.min(minZ, position.z());
            maxZ = Math.max(maxZ, position.z());
        }
        if (minX == Integer.MIN_VALUE || minZ == Integer.MIN_VALUE
                || maxX == Integer.MAX_VALUE || maxZ == Integer.MAX_VALUE)
            throw new IllegalArgumentException("Unsupported border coordinates");

        // A simple loop has precisely two cardinally adjacent border columns
        // per column. This also catches self-touching/crossing outlines.
        for (final BlockPosition position : outline) {
            int neighbors = 0;
            final int x = position.x(), z = position.z();
            if (edges.contains(key(x - 1, z))) neighbors++;
            if (edges.contains(key(x + 1, z))) neighbors++;
            if (edges.contains(key(x, z - 1))) neighbors++;
            if (edges.contains(key(x, z + 1))) neighbors++;
            if (neighbors != 2)
                throw new IllegalArgumentException("Invalid closed outline at " + position);
        }

        final Set<Long> connected = new HashSet<>();
        final ArrayDeque<Long> todo = new ArrayDeque<>();
        todo.add(edges.iterator().next());
        while (!todo.isEmpty()) {
            final long cell = todo.removeFirst();
            if (!connected.add(cell)) continue;
            final int x = x(cell), z = z(cell);
            for (final long neighbor : new long[] {
                    key(x - 1, z), key(x + 1, z), key(x, z - 1), key(x, z + 1)
            }) {
                if (edges.contains(neighbor) && !connected.contains(neighbor))
                    todo.add(neighbor);
            }
        }
        if (connected.size() != edges.size())
            throw new IllegalArgumentException("Region contains disconnected outlines");

        final int ox = minX - 1, oz = minZ - 1;
        final int width = checkedSize((long) maxX - minX + 3, (long) maxZ - minZ + 3);
        final int height = maxZ - minZ + 3;
        final BitSet perimeter = new BitSet(width * height);
        for (final long cell : edges)
            perimeter.set((z(cell) - oz) * width + (x(cell) - ox));

        final BitSet exterior = new BitSet(width * height);
        final ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.add(0);
        exterior.set(0);
        while (!queue.isEmpty()) {
            final int cell = queue.removeFirst();
            final int cx = cell % width, cz = cell / width;
            if (cx > 0) visit(cell - 1, perimeter, exterior, queue);
            if (cx < width - 1) visit(cell + 1, perimeter, exterior, queue);
            if (cz > 0) visit(cell - width, perimeter, exterior, queue);
            if (cz < height - 1) visit(cell + width, perimeter, exterior, queue);
        }

        final Set<Long> filled = new HashSet<>(edges);
        for (int z = 1; z < height - 1; z++) {
            for (int x = 1; x < width - 1; x++) {
                final int cell = z * width + x;
                if (!perimeter.get(cell) && !exterior.get(cell))
                    filled.add(key(ox + x, oz + z));
            }
        }
        if (filled.size() == edges.size())
            throw new IllegalArgumentException("Region outline contains no interior");
        return filled;
    }

    private static void visit(
            int index, BitSet border, BitSet exterior, ArrayDeque<Integer> queue
    ) {
        if (border.get(index) || exterior.get(index)) return;
        exterior.set(index);
        queue.add(index);
    }

    public @NotNull PlanetBorderOutline outline() {
        return this.outline;
    }

    /** Exposes the configured outline only for editing and validation. */
    public @NotNull List<BlockPosition> blocks() {
        return this.blocks;
    }

    /** Immutable filled region columns, including configured perimeter columns. */
    public @NotNull Set<Long> cells() {
        return this.cells;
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

    /** A region's exposed owned perimeter, not an additional traversable cell. */
    public boolean isBorder(int x, int z) {
        return this.contains(x, z)
                && (!this.contains(x - 1, z) || !this.contains(x + 1, z)
                || !this.contains(x, z - 1) || !this.contains(x, z + 1));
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

    public record BlockPosition(int x, int z) {
    }
}
