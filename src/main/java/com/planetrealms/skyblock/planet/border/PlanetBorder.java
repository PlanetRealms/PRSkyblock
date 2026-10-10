package com.planetrealms.skyblock.planet.border;

import lombok.Getter;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.*;

/**
 * Immutable vertical border: each configured X/Z position represents a column
 * from the world's minimum Y to its maximum Y.
 *
 * <p>The interior is precomputed once. Movement checks are O(1), regardless of
 * outline complexity. The configured columns are excluded from the interior.</p>
 *
 * <p>Outlines must form one simple, one-block-thick, cardinally connected closed
 * loop, with exactly two neighboring border columns for every column. Gaps,
 * detached parts, intersections, and touching branches are rejected while
 * loading the config. Y and world ownership are left to the caller.</p>
 */
@Getter
public final class PlanetBorder {
    @Unmodifiable
    private final @NotNull List<@NotNull BlockPosition> blocks;
    private final @NotNull PlanetBorderItemDisplay itemDisplay;
    private final int originX;
    private final int originZ;
    private final int width;
    private final int height;
    private final @NotNull BitSet borderCells;
    private final @NotNull BitSet insideCells;


    public PlanetBorder(
            @NotNull List<@NotNull BlockPosition> blocks,
            @NotNull PlanetBorderItemDisplay itemDisplay
    ) {
        verify(blocks);

        this.blocks = Collections.unmodifiableList(blocks);
        this.itemDisplay = itemDisplay;

        int minX = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;

        for (final BlockPosition block : this.blocks) {
            minX = Math.min(minX, block.x());
            minZ = Math.min(minZ, block.z());
            maxX = Math.max(maxX, block.x());
            maxZ = Math.max(maxZ, block.z());
        }

        // Add a one-block outside margin for the flood-fill starting cell.
        final long paddedWidth = (long) maxX - minX + 3;
        final long paddedHeight = (long) maxZ - minZ + 3;

        this.originX = minX - 1;
        this.originZ = minZ - 1;
        this.width = (int) paddedWidth;
        this.height = (int) paddedHeight;

        final int area = this.width * this.height;

        this.borderCells = new BitSet(area);

        for (final BlockPosition block : this.blocks)
            this.borderCells.set(this.index(block.x(), block.z()));

        // Flood-fill the outside, then invert to obtain all enclosed cells.
        final BitSet exterior = new BitSet(area);
        final int[] queue = new int[area];

        int head = 0;
        int tail = 1;

        queue[0] = 0;
        exterior.set(0);

        while (head < tail) {
            final int current = queue[head++];
            final int x = current % this.width;
            final int z = current / this.width;

            if (x > 0) {
                final int adjacent = current - 1;

                if (!this.borderCells.get(adjacent) && !exterior.get(adjacent)) {
                    exterior.set(adjacent);
                    queue[tail++] = adjacent;
                }
            }

            if (x < this.width - 1) {
                final int adjacent = current + 1;

                if (!this.borderCells.get(adjacent) && !exterior.get(adjacent)) {
                    exterior.set(adjacent);
                    queue[tail++] = adjacent;
                }
            }

            if (z > 0) {
                final int adjacent = current - this.width;

                if (!this.borderCells.get(adjacent) && !exterior.get(adjacent)) {
                    exterior.set(adjacent);
                    queue[tail++] = adjacent;
                }
            }

            if (z < this.height - 1) {
                final int adjacent = current + this.width;

                if (!this.borderCells.get(adjacent) && !exterior.get(adjacent)) {
                    exterior.set(adjacent);
                    queue[tail++] = adjacent;
                }
            }
        }

        this.insideCells = new BitSet(area);
        this.insideCells.set(0, area);
        this.insideCells.andNot(exterior);
        this.insideCells.andNot(this.borderCells);

        if (this.insideCells.isEmpty())
            throw new IllegalArgumentException("Planet border does not enclose any blocks");
    }

    /**
     * Verifies that the provided positions form a single, complete, closed border.
     *
     * <p>Each border block must have exactly two cardinally adjacent neighbors.
     * The entire border must form one connected loop and enclose at least one
     * interior block.</p>
     *
     * <p>This method does not construct a border or modify the supplied positions.
     * It can be used to validate selections before exporting them.</p>
     *
     * @param blocks The X/Z border positions to verify.
     * @throws IllegalArgumentException If the border is invalid.
     */
    public static void verify(@NotNull List<@NotNull BlockPosition> blocks) throws IllegalArgumentException {
        if (blocks.isEmpty())
            throw new IllegalArgumentException("Planet border requires block positions");

        final Set<BlockPosition> positions = new HashSet<>(blocks);

        if (positions.size() != blocks.size())
            throw new IllegalArgumentException("Planet border contains duplicate positions");

        int minX = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;

        for (final BlockPosition block : blocks) {
            minX = Math.min(minX, block.x());
            minZ = Math.min(minZ, block.z());
            maxX = Math.max(maxX, block.x());
            maxZ = Math.max(maxZ, block.z());
        }

        final long width = (long) maxX - minX + 3;
        final long height = (long) maxZ - minZ + 3;

        if (minX == Integer.MIN_VALUE || minZ == Integer.MIN_VALUE
                || width > Integer.MAX_VALUE || height > Integer.MAX_VALUE
                || width * height > Integer.MAX_VALUE)
            throw new IllegalArgumentException("Planet border has an unsupported coordinate range");

        // Every border block must connect to exactly two adjacent blocks.
        for (final BlockPosition block : blocks) {
            final int x = block.x();
            final int z = block.z();

            int neighbors = 0;

            if (positions.contains(new BlockPosition(x - 1, z))) neighbors++;
            if (positions.contains(new BlockPosition(x + 1, z))) neighbors++;
            if (positions.contains(new BlockPosition(x, z - 1))) neighbors++;
            if (positions.contains(new BlockPosition(x, z + 1))) neighbors++;

            if (neighbors != 2)
                throw new IllegalArgumentException(
                        "Planet border is not a closed one-block-wide outline at X="
                                + x + ", Z=" + z
                                + " (expected 2 adjacent border blocks, found " + neighbors + ")"
                );
        }

        // Traverse the loop to verify connectivity and calculate its area.
        final BlockPosition start = blocks.getFirst();

        BlockPosition previous = null;
        BlockPosition current = start;

        int visited = 0;
        long twiceArea = 0;

        do {
            final int x = current.x();
            final int z = current.z();

            final BlockPosition[] neighbors = {
                    new BlockPosition(x - 1, z),
                    new BlockPosition(x + 1, z),
                    new BlockPosition(x, z - 1),
                    new BlockPosition(x, z + 1)
            };

            BlockPosition next = null;

            for (final BlockPosition neighbor : neighbors) {
                if (positions.contains(neighbor) && !neighbor.equals(previous)) {
                    next = neighbor;
                    break;
                }
            }

            if (next == null)
                throw new IllegalArgumentException("Planet border has an unfinished section");

            // Shoelace formula, using coordinates relative to the minimum.
            final long currentX = (long) current.x() - minX;
            final long currentZ = (long) current.z() - minZ;
            final long nextX = (long) next.x() - minX;
            final long nextZ = (long) next.z() - minZ;

            twiceArea += currentX * nextZ - nextX * currentZ;

            previous = current;
            current = next;

            visited++;

            if (visited > positions.size())
                throw new IllegalArgumentException("Planet border contains an invalid loop");

        } while (!current.equals(start));

        if (visited != positions.size())
            throw new IllegalArgumentException(
                    "Planet border contains disconnected sections; provide one complete closed outline"
            );

        // Pick's theorem: interior = area - boundary / 2 + 1.
        // All consecutive positions are exactly one block apart.
        final long twiceInterior = Math.abs(twiceArea) - positions.size() + 2;

        if (twiceInterior <= 0)
            throw new IllegalArgumentException("Planet border does not enclose any blocks");
    }

    /**
     * Constant-time check of a block's X/Z position; border cells are excluded.
     */
    public boolean contains(int blockX, int blockZ) {
        final int index = this.index(blockX, blockZ);
        return index >= 0 && this.insideCells.get(index);
    }

    /**
     * Floor the coordinates to block positions, including negative coordinates.
     */
    public boolean contains(double x, double z) {
        if (!Double.isFinite(x) || !Double.isFinite(z)
                || x < Integer.MIN_VALUE || x >= (double) Integer.MAX_VALUE + 1
                || z < Integer.MIN_VALUE || z >= (double) Integer.MAX_VALUE + 1)
            return false;
        return this.contains((int) Math.floor(x), (int) Math.floor(z));
    }

    public boolean contains(@NotNull Location location) {
        return this.contains(location.getBlockX(), location.getBlockZ());
    }

    public boolean isBorder(int blockX, int blockZ) {
        final int index = this.index(blockX, blockZ);
        return index >= 0 && this.borderCells.get(index);
    }

    private int index(int blockX, int blockZ) {
        final long x = (long) blockX - this.originX;
        final long z = (long) blockZ - this.originZ;
        if (x < 0 || x >= this.width || z < 0 || z >= this.height)
            return -1;
        return (int) (z * this.width + x);
    }

    public record BlockPosition(int x, int z) {
    }
}
