package com.planetrealms.skyblock.planet.border;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Renders a planet's configured X/Z outline as stretched custom ItemDisplays.
 *
 * <p>Adjacent columns form a closed outline. Consecutive edges along the same
 * axis are merged into a single display, rotated for X/Z orientation. Segments
 * are split at chunk boundaries so entity lifetimes follow loaded chunks
 * without forcing any chunks to load.</p>
 *
 * <p>This is visual only: the PlanetBorder handles actual access checks.</p>
 */
public final class PlanetBorderDisplayRenderer {
    private static final float QUARTER_TURN = (float) (-Math.PI / 2.0);

    private final @NotNull World world;
    private final @NotNull PlanetBorderItemDisplay configuration;
    private final @NotNull ItemStack item;
    private final @NotNull Map<Long, List<Segment>> segmentsByChunk = new HashMap<>();
    private final @NotNull Map<Long, List<ItemDisplay>> displaysByChunk = new HashMap<>();

    public PlanetBorderDisplayRenderer(@NotNull World world, @NotNull PlanetBorder border) {
        this.world = world;
        this.configuration = Objects.requireNonNull(border.getItemDisplay(), "Missing planet border item display");

        if (this.configuration.height() <= 0)
            throw new IllegalArgumentException("Planet border item display height must be positive");
        if (this.configuration.y() < world.getMinHeight() || this.configuration.y() >= world.getMaxHeight())
            throw new IllegalArgumentException("Planet border item display Y is outside the world height");

        this.item = Objects.requireNonNull(this.configuration.item(), "Missing planet border item")
                .build();

        final Set<PlanetBorder.BlockPosition> corners = new HashSet<>();

        for (final PlanetBorder.BlockPosition block : border.getBlocks()) {
            final int x = block.x();
            final int z = block.z();

            final boolean hasXNeighbor = border.isBorder(x - 1, z) || border.isBorder(x + 1, z);
            final boolean hasZNeighbor = border.isBorder(x, z - 1) || border.isBorder(x, z + 1);

            if (hasXNeighbor && hasZNeighbor)
                corners.add(block);

            // Each undirected outline edge is visited once, from its smaller
            // coordinate. Edges connect block centers, including at corners.
            if (border.isBorder(x + 1, z))
                this.addEdge(Axis.X, x, z);

            if (border.isBorder(x, z + 1))
                this.addEdge(Axis.Z, x, z);
        }

        // Joining only within a chunk ensures unloading a chunk does not
        // remove a display which also belongs to an adjacent loaded chunk.
        this.segmentsByChunk.replaceAll((key, segments) -> mergeSegments(segments, corners));
    }

    /**
     * Spawns visuals for already loaded border chunks, without loading more.
     */
    public void spawnLoadedChunks() {
        for (final long key : this.segmentsByChunk.keySet()) {
            final int chunkX = (int) (key >> 32);
            final int chunkZ = (int) key;

            if (this.world.isChunkLoaded(chunkX, chunkZ))
                this.spawnChunk(chunkX, chunkZ);
        }
    }

    /**
     * Renders the merged, chunk-local segments exactly once per chunk.
     */
    public void spawnChunk(int chunkX, int chunkZ) {
        final long key = chunkKey(chunkX, chunkZ);
        final List<Segment> segments = this.segmentsByChunk.get(key);
        if (segments == null || this.displaysByChunk.containsKey(key))
            return;

        final List<ItemDisplay> spawned = new ArrayList<>(segments.size());
        this.displaysByChunk.put(key, spawned);

        try {
            for (final Segment segment : segments)
                spawned.add(this.spawnDisplay(segment));
        } catch (RuntimeException e) {
            this.removeChunk(chunkX, chunkZ);
            throw e;
        }
    }

    /**
     * Removes only this chunk's displays.
     */
    public void removeChunk(int chunkX, int chunkZ) {
        final List<ItemDisplay> displays = this.displaysByChunk.remove(chunkKey(chunkX, chunkZ));
        if (displays == null)
            return;

        for (final ItemDisplay display : displays)
            display.remove();
    }

    /**
     * Removes the planet's displays on shutdown or border upgrade.
     */
    public void removeAll() {
        for (final List<ItemDisplay> displays : this.displaysByChunk.values()) {
            for (final ItemDisplay display : displays)
                display.remove();
        }

        this.displaysByChunk.clear();
    }

    /**
     * Splits an edge at the chunk boundary, if it crosses one.
     * The two halves are merged with other collinear edges in their chunks.
     */
    private void addEdge(@NotNull Axis axis, int x, int z) {
        final int chunkX = x >> 4;
        final int chunkZ = z >> 4;
        final double start = (axis == Axis.X ? x : z) + 0.5;
        final double end = start + 1.0;
        final int fixed = axis == Axis.X ? z : x;

        final int nextChunk = (axis == Axis.X ? x + 1 : z + 1) >> 4;
        final int currentChunk = axis == Axis.X ? chunkX : chunkZ;

        if (nextChunk == currentChunk) {
            this.addSegment(chunkX, chunkZ, new Segment(axis, fixed, start, end));
            return;
        }

        // A cardinal one-block edge crosses exactly one integer chunk boundary.
        final double boundary = (axis == Axis.X ? x : z) + 1.0;
        this.addSegment(chunkX, chunkZ, new Segment(axis, fixed, start, boundary));

        if (axis == Axis.X)
            this.addSegment(nextChunk, chunkZ, new Segment(axis, fixed, boundary, end));
        else
            this.addSegment(chunkX, nextChunk, new Segment(axis, fixed, boundary, end));
    }

    private void addSegment(int chunkX, int chunkZ, @NotNull Segment segment) {
        this.segmentsByChunk.computeIfAbsent(
                chunkKey(chunkX, chunkZ),
                _ -> new ArrayList<>()
        ).add(segment);
    }

    /**
     * Joins touching collinear intervals in a chunk. Corner endpoints extend
     * another half block so each outline's visible wall covers the full
     * corresponding border blocks instead of stopping at their centers.
     */
    private static @NotNull List<Segment> mergeSegments(
            @NotNull List<Segment> segments,
            @NotNull Set<PlanetBorder.BlockPosition> corners
    ) {
        segments.sort(
                Comparator.comparing(Segment::axis)
                        .thenComparingInt(Segment::fixed)
                        .thenComparingDouble(Segment::start)
        );

        final List<Segment> merged = new ArrayList<>();

        for (final Segment segment : segments) {
            final int lastIndex = merged.size() - 1;
            final Segment last = lastIndex >= 0 ? merged.get(lastIndex) : null;

            if (last != null
                    && last.axis() == segment.axis()
                    && last.fixed() == segment.fixed()
                    && last.end() >= segment.start()) {
                merged.set(lastIndex, new Segment(
                        last.axis(),
                        last.fixed(),
                        last.start(),
                        Math.max(last.end(), segment.end())
                ));
            } else
                merged.add(segment);
        }

        final List<Segment> extended = new ArrayList<>(merged.size());

        for (final Segment segment : merged) {
            double start = segment.start();
            double end = segment.end();

            // Centers end in .5; integer endpoints come from clipping at a
            // chunk boundary and must not be extended into the next chunk.
            if (isBlockCenter(start) && corners.contains(endpoint(segment, start)))
                start -= 0.5;
            if (isBlockCenter(end) && corners.contains(endpoint(segment, end)))
                end += 0.5;

            extended.add(new Segment(segment.axis(), segment.fixed(), start, end));
        }

        return extended;
    }

    private static boolean isBlockCenter(double coordinate) {
        return coordinate - Math.floor(coordinate) == 0.5;
    }

    private static @NotNull PlanetBorder.BlockPosition endpoint(@NotNull Segment segment, double coordinate) {
        final int varying = (int) Math.floor(coordinate);

        return segment.axis() == Axis.X
                ? new PlanetBorder.BlockPosition(varying, segment.fixed())
                : new PlanetBorder.BlockPosition(segment.fixed(), varying);
    }

    private @NotNull ItemDisplay spawnDisplay(@NotNull Segment segment) {
        final double center = (segment.start() + segment.end()) / 2.0;
        final Location location = segment.axis() == Axis.X
                ? new Location(this.world, center, this.configuration.y(), segment.fixed() + 0.5)
                : new Location(this.world, segment.fixed() + 0.5, this.configuration.y(), center);

        // The custom model extends one unit along local X. Rotate its X axis
        // onto world Z for north/south walls, then stretch the long axis.
        final Quaternionf rotation = new Quaternionf();
        if (segment.axis() == Axis.Z)
            rotation.rotateY(QUARTER_TURN);

        final float length = (float) (segment.end() - segment.start());

        return this.world.spawn(location, ItemDisplay.class, display -> {
            display.setPersistent(false);
            display.setGravity(false);
            display.setInvulnerable(true);
            display.setSilent(true);

            display.setItemStack(this.item.clone());
            display.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.NONE);
            display.setBillboard(Display.Billboard.FIXED);

            display.setTransformation(new Transformation(
                    new Vector3f(0f, 0f, 0f),
                    rotation,
                    new Vector3f(length, this.configuration.height(), 1f),
                    new Quaternionf()
            ));

            // The stretched model can extend below the entity origin. A
            // culling box starting at entity Y incorrectly hides it for
            // grounded players. Zero dimensions disable client frustum
            // culling; chunk loading and view range still limit visibility.
            display.setDisplayWidth(0f);
            display.setDisplayHeight(0f);
            display.setViewRange(4f);
            display.setShadowRadius(0f);
            display.setShadowStrength(0f);
        });
    }

    private static long chunkKey(int chunkX, int chunkZ) {
        return ((long) chunkX << 32) | (chunkZ & 0xffffffffL);
    }

    private enum Axis {
        X,
        Z
    }

    /**
     * One merged, cardinal, chunk-local horizontal wall interval.
     * The X/Z coordinate along the axis uses world units, not block indices.
     */
    private record Segment(@NotNull Axis axis, int fixed, double start, double end) {
    }
}
