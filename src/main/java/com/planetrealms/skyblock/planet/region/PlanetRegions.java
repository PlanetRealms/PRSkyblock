package com.planetrealms.skyblock.planet.region;

import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.skyblock.requirement.ActionRequirement;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Immutable, validated regional layout for a planet template.
 *
 * <p>Regions own individual X/Z columns. Physical adjacency is derived from
 * touching columns; configured unlock links additionally restrict progression.</p>
 */
public final class PlanetRegions {
    private final @NotNull String startingRegion;
    private final @NotNull Map<String, Region> regions;
    private final @NotNull Map<Long, String> owners;
    private final @NotNull Map<String, Set<String>> neighbors;

    public PlanetRegions(
            @NotNull String startingRegion,
            @NotNull Map<String, Region> regions
    ) {
        this.startingRegion = startingRegion;
        this.regions = Map.copyOf(regions);
        if (!this.regions.containsKey(startingRegion))
            throw new IllegalArgumentException("Unknown starting region: " + startingRegion);

        final Map<Long, String> ownership = new HashMap<>();
        for (final var entry : this.regions.entrySet()) {
            if (entry.getValue().columns().isEmpty())
                throw new IllegalArgumentException("Empty region: " + entry.getKey());
            validateConnected(entry.getKey(), entry.getValue().columns());
            for (final PlanetBorder.BlockPosition point : entry.getValue().columns()) {
                final String old = ownership.putIfAbsent(key(point.x(), point.z()), entry.getKey());
                if (old != null)
                    throw new IllegalArgumentException("Overlapping regions: " + old + ", " + entry.getKey());
            }
            for (final String destination : entry.getValue().unlocks()) {
                if (!this.regions.containsKey(destination) || entry.getKey().equals(destination))
                    throw new IllegalArgumentException("Invalid unlock target " + destination + " for " + entry.getKey());
            }
        }
        this.owners = Map.copyOf(ownership);

        final Map<String, Set<String>> adjacent = new HashMap<>();
        for (final String id : this.regions.keySet())
            adjacent.put(id, new HashSet<>());

        for (final var owner : ownership.entrySet()) {
            final int x = (int) (owner.getKey() >> 32);
            final int z = (int) owner.getKey().longValue();
            for (final long other : new long[]{key(x + 1, z), key(x - 1, z), key(x, z + 1), key(x, z - 1)}) {
                final String neighbor = ownership.get(other);
                if (neighbor != null && !neighbor.equals(owner.getValue()))
                    adjacent.get(owner.getValue()).add(neighbor);
            }
        }

        for (final var entry : this.regions.entrySet()) {
            for (final String target : entry.getValue().unlocks()) {
                if (!adjacent.get(entry.getKey()).contains(target))
                    throw new IllegalArgumentException(entry.getKey() + " cannot unlock nonadjacent " + target);
            }
        }

        final Set<String> reachable = new HashSet<>();
        final ArrayDeque<String> queue = new ArrayDeque<>();
        reachable.add(startingRegion);
        queue.add(startingRegion);
        while (!queue.isEmpty()) {
            for (final String id : this.regions.get(queue.removeFirst()).unlocks()) {
                if (reachable.add(id))
                    queue.add(id);
            }
        }
        if (!reachable.containsAll(this.regions.keySet()))
            throw new IllegalArgumentException("Unreachable regions: " + difference(this.regions.keySet(), reachable));

        final Map<String, Set<String>> immutable = new HashMap<>();
        adjacent.forEach((id, set) -> immutable.put(id, Set.copyOf(set)));
        this.neighbors = Map.copyOf(immutable);
    }

    public @NotNull String startingRegion() {
        return this.startingRegion;
    }

    public @NotNull Map<String, Region> regions() {
        return this.regions;
    }

    public @NotNull Set<String> neighbors(@NotNull String id) {
        return this.neighbors.getOrDefault(id, Set.of());
    }

    public boolean canUnlock(@NotNull Set<String> unlocked, @NotNull String id) {
        if (!this.regions.containsKey(id) || unlocked.contains(id))
            return false;

        for (final String owned : unlocked) {
            final Region region = this.regions.get(owned);
            if (region != null && region.unlocks().contains(id))
                return true;
        }
        return false;
    }

    public @NotNull Set<PlanetBorder.BlockPosition> unlockedColumns(@NotNull Set<String> unlocked) {
        final Set<PlanetBorder.BlockPosition> selected = new HashSet<>();
        for (final var entry : this.regions.entrySet()) {
            if (unlocked.contains(entry.getKey()))
                selected.addAll(entry.getValue().columns());
        }
        return Set.copyOf(selected);
    }

    public boolean contains(@NotNull Set<String> unlocked, int x, int z) {
        return unlocked.contains(this.owners.get(key(x, z)));
    }

    public @NotNull List<PlanetBorder.BlockPosition> boundaryColumns(@NotNull Set<String> unlocked) {
        final Set<Long> selected = new HashSet<>();
        for (final var entry : this.owners.entrySet()) {
            if (unlocked.contains(entry.getValue()))
                selected.add(entry.getKey());
        }

        final List<PlanetBorder.BlockPosition> boundary = new ArrayList<>();
        for (final long position : selected) {
            final int x = (int) (position >> 32);
            final int z = (int) position;
            if (!selected.contains(key(x + 1, z))
                    || !selected.contains(key(x - 1, z))
                    || !selected.contains(key(x, z + 1))
                    || !selected.contains(key(x, z - 1)))
                boundary.add(new PlanetBorder.BlockPosition(x, z));
        }
        return List.copyOf(boundary);
    }

    private static void validateConnected(
            @NotNull String id,
            @NotNull Set<PlanetBorder.BlockPosition> columns
    ) {
        final Set<PlanetBorder.BlockPosition> seen = new HashSet<>();
        final ArrayDeque<PlanetBorder.BlockPosition> queue = new ArrayDeque<>();
        final PlanetBorder.BlockPosition start = columns.iterator().next();
        seen.add(start);
        queue.add(start);

        while (!queue.isEmpty()) {
            final var point = queue.removeFirst();
            final int x = point.x(), z = point.z();
            for (final var candidate : List.of(
                    new PlanetBorder.BlockPosition(x + 1, z),
                    new PlanetBorder.BlockPosition(x - 1, z),
                    new PlanetBorder.BlockPosition(x, z + 1),
                    new PlanetBorder.BlockPosition(x, z - 1)
            )) {
                if (columns.contains(candidate) && seen.add(candidate))
                    queue.addLast(candidate);
            }
        }

        if (seen.size() != columns.size())
            throw new IllegalArgumentException("Disconnected columns in region " + id);
    }

    private static @NotNull Set<String> difference(Set<String> all, Set<String> contained) {
        final Set<String> result = new HashSet<>(all);
        result.removeAll(contained);
        return result;
    }

    private static long key(int x, int z) {
        return ((long) x << 32) | (z & 0xFFFFFFFFL);
    }

    public record Region(
            @NotNull Set<@NotNull PlanetBorder.BlockPosition> columns,
            @NotNull Set<@NotNull String> unlocks,
            @NotNull List<@NotNull ActionRequirement> requirements
    ) {
        public Region(@NotNull Set<PlanetBorder.BlockPosition> columns,
                      @NotNull Set<String> unlocks) {
            this(columns, unlocks, List.of());
        }

        public Region {
            columns = Set.copyOf(columns);
            unlocks = Set.copyOf(unlocks);
            requirements = List.copyOf(requirements);
        }
    }
}
