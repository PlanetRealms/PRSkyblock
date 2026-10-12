package com.planetrealms.skyblock.planet.region;

import com.planetrealms.skyblock.planet.border.PlanetBorder;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Immutable template region graph compatible with PRRegionTool's JSON export.
 *
 * <p>Columns are exclusively owned by one region. Adjacency is physical,
 * while directed unlock links control gameplay progression independently.</p>
 */
public record PlanetRegionsConfig(
        @NotNull String startingRegion,
        @NotNull Map<String, PlanetRegion> regions
) {
    public PlanetRegionsConfig {
        regions = Map.copyOf(regions);
    }

    /** Validate the entire layout, not only individual region polygons. */
    public void validate() {
        if (!this.regions.containsKey(this.startingRegion))
            throw new IllegalArgumentException("Unknown starting region: " + this.startingRegion);

        final Map<Long, String> ownership = new HashMap<>();
        for (final var entry : this.regions.entrySet()) {
            final String id = entry.getKey();
            final PlanetRegion region = entry.getValue();
            if (!id.matches("[a-z0-9_-]{1,40}"))
                throw new IllegalArgumentException("Invalid region ID: " + id);
            if (region.border().cells().isEmpty())
                throw new IllegalArgumentException("Empty region: " + id);

            // Region polygons are already individually checked by the editor.
            // Repeat the important connectivity check on server load.
            validateConnected(id, region.border().cells());

            for (final long cell : region.border().cells()) {
                final String previous = ownership.putIfAbsent(cell, id);
                if (previous != null)
                    throw new IllegalArgumentException(
                            "Overlapping regions " + previous + " and " + id
                                    + " at " + PlanetBorder.x(cell) + "," + PlanetBorder.z(cell)
                    );
            }
        }

        for (final var entry : this.regions.entrySet()) {
            final String from = entry.getKey();
            for (final String target : entry.getValue().unlocks()) {
                if (from.equals(target) || !this.regions.containsKey(target))
                    throw new IllegalArgumentException("Unknown/self unlock link: " + from + " -> " + target);
                if (!adjacent(entry.getValue().border().cells(), this.regions.get(target).border().cells()))
                    throw new IllegalArgumentException("Nonadjacent unlock link: " + from + " -> " + target);
            }
        }

        final Set<String> reached = new HashSet<>();
        final ArrayDeque<String> pending = new ArrayDeque<>();
        pending.add(this.startingRegion);
        while (!pending.isEmpty()) {
            final String from = pending.removeFirst();
            if (!reached.add(from)) continue;
            pending.addAll(this.regions.get(from).unlocks());
        }

        if (reached.size() != this.regions.size()) {
            final Set<String> unreachable = new HashSet<>(this.regions.keySet());
            unreachable.removeAll(reached);
            throw new IllegalArgumentException("Unreachable regions: " + unreachable);
        }
    }

    public boolean canUnlock(@NotNull Set<String> unlocked, @NotNull String target) {
        if (unlocked.contains(target) || !this.regions.containsKey(target))
            return false;

        for (final String id : unlocked) {
            final PlanetRegion source = this.regions.get(id);
            if (source != null && source.unlocks().contains(target))
                return true;
        }
        return false;
    }

    /** Rebuild once on an unlock; never on PlayerMoveEvent. */
    public @NotNull PlanetBorder border(@NotNull Set<String> unlocked) {
        if (!unlocked.contains(this.startingRegion))
            throw new IllegalArgumentException("Starting region is not unlocked");

        final Set<Long> columns = new HashSet<>();
        for (final String id : unlocked) {
            final PlanetRegion region = this.regions.get(id);
            if (region == null)
                throw new IllegalArgumentException("Unknown saved region: " + id);
            columns.addAll(region.border().cells());
        }
        return PlanetBorder.fromCells(columns);
    }

    private static boolean adjacent(Set<Long> first, Set<Long> second) {
        for (final long cell : first) {
            final int x = PlanetBorder.x(cell), z = PlanetBorder.z(cell);
            if (second.contains(PlanetBorder.key(x + 1, z))
                    || second.contains(PlanetBorder.key(x - 1, z))
                    || second.contains(PlanetBorder.key(x, z + 1))
                    || second.contains(PlanetBorder.key(x, z - 1)))
                return true;
        }
        return false;
    }

    private static void validateConnected(String id, Set<Long> columns) {
        final Set<Long> visited = new HashSet<>();
        final ArrayDeque<Long> queue = new ArrayDeque<>();
        queue.add(columns.iterator().next());
        while (!queue.isEmpty()) {
            final long cell = queue.removeFirst();
            if (!visited.add(cell)) continue;
            final int x = PlanetBorder.x(cell), z = PlanetBorder.z(cell);
            for (final long candidate : new long[]{
                    PlanetBorder.key(x + 1, z), PlanetBorder.key(x - 1, z),
                    PlanetBorder.key(x, z + 1), PlanetBorder.key(x, z - 1)
            }) {
                if (columns.contains(candidate) && !visited.contains(candidate))
                    queue.add(candidate);
            }
        }

        if (visited.size() != columns.size())
            throw new IllegalArgumentException("Disconnected region columns: " + id);
    }
}
