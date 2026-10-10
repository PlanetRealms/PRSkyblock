package com.planetrealms.skyblock.planet.border;

import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

import java.util.BitSet;
import java.util.List;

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
public final class PlanetBorder {
    private final @NotNull List<@NotNull BlockPosition> blocks;
    private final @NotNull PlanetBorderVisuals visuals;
    private final int originX;
    private final int originZ;
    private final int width;
    private final int height;
    private final @NotNull BitSet borderCells;
    private final @NotNull BitSet insideCells;

    public PlanetBorder(@NotNull List<@NotNull BlockPosition> blocks) {
        this(blocks, PlanetBorderVisuals.defaults());
    }

    public PlanetBorder(
            @NotNull List<@NotNull BlockPosition> blocks,
            @NotNull PlanetBorderVisuals visuals
    ) {
        this.visuals = visuals;
        if (blocks.isEmpty())
            throw new IllegalArgumentException("Planet border requires block positions");

        this.blocks = List.copyOf(blocks);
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
        if (minX == Integer.MIN_VALUE || minZ == Integer.MIN_VALUE
                || paddedWidth > Integer.MAX_VALUE || paddedHeight > Integer.MAX_VALUE
                || paddedWidth * paddedHeight > Integer.MAX_VALUE)
            throw new IllegalArgumentException("Planet border has an unsupported coordinate range");

        this.originX = minX - 1;
        this.originZ = minZ - 1;
        this.width = (int) paddedWidth;
        this.height = (int) paddedHeight;
        final int area = this.width * this.height;

        this.borderCells = new BitSet(area);
        for (final BlockPosition block : this.blocks) {
            final int index = this.index(block.x(), block.z());
            if (this.borderCells.get(index))
                throw new IllegalArgumentException("Duplicate planet border block: " + block);
            this.borderCells.set(index);
        }

        // Reject broken outlines before calculating the enclosed area. A missing
        // block on any edge or corner leaves an endpoint with fewer than two
        // neighbors. Extra neighbors indicate touching/branching outlines that
        // cannot be unambiguously validated as a single closed loop.
        this.validateClosedOutline();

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
     * Validate a single closed X/Z loop, before allowing it to be used in game.
     * The configured coordinates must be consecutive by block face, not just
     * diagonally adjacent. This also prevents a secondary unfinished section
     * from being hidden by another otherwise-closed portion of the border.
     */
    private void validateClosedOutline() {
        for (final BlockPosition block : this.blocks) {
            final int index = this.index(block.x(), block.z());
            int neighbors = 0;
            if (this.borderCells.get(index - 1)) neighbors++;
            if (this.borderCells.get(index + 1)) neighbors++;
            if (this.borderCells.get(index - this.width)) neighbors++;
            if (this.borderCells.get(index + this.width)) neighbors++;

            if (neighbors != 2)
                throw new IllegalArgumentException(
                        "Planet border is not a closed one-block-wide outline at X="
                                + block.x() + ", Z=" + block.z()
                                + " (expected 2 adjacent border blocks, found " + neighbors + ")"
                );
        }

        // Every valid simple loop is connected. Two separate closed outlines
        // would also have two neighbors each, so check connectivity explicitly.
        final BitSet visited = new BitSet(this.width * this.height);
        final int[] queue = new int[this.blocks.size()];
        final BlockPosition first = this.blocks.getFirst();
        final int startingIndex = this.index(first.x(), first.z());
        queue[0] = startingIndex;
        visited.set(startingIndex);
        int head = 0;
        int tail = 1;

        while (head < tail) {
            final int current = queue[head++];
            final int[] adjacent = {
                    current - 1,
                    current + 1,
                    current - this.width,
                    current + this.width
            };

            for (final int next : adjacent) {
                if (this.borderCells.get(next) && !visited.get(next)) {
                    visited.set(next);
                    queue[tail++] = next;
                }
            }
        }

        if (tail != this.blocks.size())
            throw new IllegalArgumentException(
                    "Planet border contains disconnected sections; provide one complete closed outline"
            );
    }

    /** Visual effects associated with this specific border. */
    public @NotNull PlanetBorderVisuals visuals() {
        return this.visuals;
    }

    /** Unmodifiable configured border columns, usable by renderers. */
    public @NotNull List<@NotNull BlockPosition> blocks() {
        return this.blocks;
    }

    /** Constant-time check of a block's X/Z position; border cells are excluded. */
    public boolean contains(int blockX, int blockZ) {
        final int index = this.index(blockX, blockZ);
        return index >= 0 && this.insideCells.get(index);
    }

    /** Floor the coordinates to block positions, including negative coordinates. */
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
