
package com.planetrealms.skyblock.planet.border;

import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

import java.util.BitSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
 *
 * <p>Inward bounce targets are precomputed for border columns. Nearby exterior
 * positions can reuse these targets without recalculating the interior.</p>
 */
public final class PlanetBorder {
    private static final int BOUNCE_SEARCH_RADIUS = 3;

    private final @NotNull List<@NotNull BlockPosition> blocks;
    private final int originX;
    private final int originZ;
    private final int width;
    private final int height;
    private final @NotNull BitSet borderCells;
    private final @NotNull BitSet insideCells;
    private final @NotNull Map<Long, BlockPosition> bounceTargets;

    public PlanetBorder(@NotNull List<@NotNull BlockPosition> blocks) {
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

        // Validate the outline before calculating the enclosed area.
        this.validateClosedOutline();

        // Flood-fill the exterior.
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

        // Calculate bounce targets once, after the interior is known.
        this.bounceTargets = this.calculateBounceTargets();
    }

    /**
     * Validate a single closed X/Z loop, before allowing it to be used in game.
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

        // Check connectivity to reject multiple separate closed outlines.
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

    /**
     * Precomputes one interior bounce destination for each border column.
     *
     * <p>Normally an interior column is immediately adjacent to the border.
     * Diagonal neighbors are also considered, allowing convex corners to
     * bounce correctly. More complex outlines are handled by expanding the
     * search during construction, never during ordinary movement checks.</p>
     */
    private @NotNull Map<Long, BlockPosition> calculateBounceTargets() {
        final Map<Long, BlockPosition> targets = new HashMap<>();

        for (final BlockPosition border : this.blocks) {
            final BlockPosition target = this.findNearestInterior(border);
            targets.put(key(border.x(), border.z()), target);
        }

        return Map.copyOf(targets);
    }

    /**
     * Finds the nearest interior column around a border column.
     * Executed only when the border is constructed.
     */
    private @NotNull BlockPosition findNearestInterior(@NotNull BlockPosition border) {
        final int maxRadius = Math.max(this.width, this.height);

        for (int radius = 1; radius < maxRadius; radius++) {
            BlockPosition nearest = null;
            double nearestDistance = Double.POSITIVE_INFINITY;

            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    // Only inspect the new outer ring.
                    if (Math.abs(dx) != radius && Math.abs(dz) != radius)
                        continue;

                    final long x = (long) border.x() + dx;
                    final long z = (long) border.z() + dz;

                    if (x < Integer.MIN_VALUE || x > Integer.MAX_VALUE
                            || z < Integer.MIN_VALUE || z > Integer.MAX_VALUE)
                        continue;

                    if (!this.contains((int) x, (int) z))
                        continue;

                    final double distance = (double) dx * dx + (double) dz * dz;

                    if (distance < nearestDistance) {
                        nearestDistance = distance;
                        nearest = new BlockPosition((int) x, (int) z);
                    }
                }
            }

            if (nearest != null)
                return nearest;
        }

        throw new IllegalStateException(
                "Could not find an interior bounce target for border column: " + border
        );
    }

    /**
     * Gets a precomputed interior column to bounce a player toward.
     *
     * <p>A direct border-column lookup is O(1). Positions a few blocks beyond
     * the border use a bounded local search. Players unusually far outside
     * use a nearest-border fallback.</p>
     *
     * @param blockX Player block X coordinate
     * @param blockZ Player block Z coordinate
     * @return An interior bounce destination
     */
    public @NotNull BlockPosition getBounceTarget(int blockX, int blockZ) {
        final BlockPosition direct = this.bounceTargets.get(key(blockX, blockZ));

        if (direct != null)
            return direct;

        // Check nearby border columns for small overshoots.
        for (int radius = 1; radius <= BOUNCE_SEARCH_RADIUS; radius++) {
            BlockPosition nearest = null;
            double nearestDistance = Double.POSITIVE_INFINITY;

            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.abs(dx) != radius && Math.abs(dz) != radius)
                        continue;

                    final long x = (long) blockX + dx;
                    final long z = (long) blockZ + dz;

                    if (x < Integer.MIN_VALUE || x > Integer.MAX_VALUE
                            || z < Integer.MIN_VALUE || z > Integer.MAX_VALUE)
                        continue;

                    final BlockPosition candidate = this.bounceTargets.get(
                            key((int) x, (int) z)
                    );

                    if (candidate == null)
                        continue;

                    final double distance = distanceSquared(
                            blockX, blockZ, candidate.x(), candidate.z()
                    );

                    if (distance < nearestDistance) {
                        nearestDistance = distance;
                        nearest = candidate;
                    }
                }
            }

            if (nearest != null)
                return nearest;
        }

        // Exceptional fallback: the player is far outside the border.
        // This is not used during normal border collisions.
        BlockPosition nearestBorder = null;
        double nearestDistance = Double.POSITIVE_INFINITY;

        for (final BlockPosition border : this.blocks) {
            final double distance = distanceSquared(
                    blockX, blockZ, border.x(), border.z()
            );

            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearestBorder = border;
            }
        }

        if (nearestBorder == null)
            throw new IllegalStateException("Planet border has no configured blocks");

        return this.bounceTargets.get(key(nearestBorder.x(), nearestBorder.z()));
    }

    private static double distanceSquared(int x1, int z1, int x2, int z2) {
        final double dx = (double) x1 - x2;
        final double dz = (double) z1 - z2;

        return dx * dx + dz * dz;
    }

    private static long key(int x, int z) {
        return ((long) x << 32) | (z & 0xFFFFFFFFL);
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
