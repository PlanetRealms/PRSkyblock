package com.planetrealms.skyblock.planet.region;

import com.planetrealms.skyblock.planet.border.PlanetBorder;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.*;

@UtilityClass
@NotNullByDefault
public class PlanetRegionsConfigUtils {

    /**
     * Validate the entire layout, not only individual region polygons.
     */
    public static void validate(PlanetRegionsConfig planetRegionsConfig) {
        final String startingRegion = planetRegionsConfig.getStartingRegion();
        final Map<String, PlanetRegionConfig> regions = planetRegionsConfig.getRegions();
        
        if (!regions.containsKey(startingRegion))
            throw new IllegalArgumentException("Unknown starting region: " + startingRegion);

        final Map<Long, String> ownership = new HashMap<>();
        for (final var region : regions.values()) {
            final String id = region.id();
            if (!id.matches("[a-z0-9_-]{1,40}"))
                throw new IllegalArgumentException("Invalid region ID: " + id);
            if (region.border().getCells().isEmpty())
                throw new IllegalArgumentException("Empty region: " + id);

            // Region polygons are already individually checked by the editor.
            // Repeat the important connectivity check on server load.
            validateConnected(id, region.border().getCells());

            for (final long cell : region.border().getCells()) {
                final String previous = ownership.putIfAbsent(cell, id);
                if (previous != null)
                    throw new IllegalArgumentException(
                            "Overlapping regionsConfig " + previous + " and " + id
                                    + " at " + PlanetBorder.x(cell) + "," + PlanetBorder.z(cell)
                    );
            }
        }

        for (final var region : regions.values()) {
            final String from = region.id();
            for (final String target : region.unlocksRegions()) {
                if (from.equals(target) || !regions.containsKey(target))
                    throw new IllegalArgumentException("Unknown/self unlock link: " + from + " -> " + target);
                if (!adjacent(region.border().getCells(), regions.get(target).border().getCells()))
                    throw new IllegalArgumentException("Nonadjacent unlock link: " + from + " -> " + target);
            }
        }

        final Set<String> reached = reachable(planetRegionsConfig, regions.keySet());

        if (reached.size() != regions.keySet().size()) {
            final Set<String> unreachable = new HashSet<>(regions.keySet());
            unreachable.removeAll(reached);
            throw new IllegalArgumentException("Unreachable regionsConfig: " + unreachable);
        }
    }

    public static boolean adjacent(Set<Long> first, Set<Long> second) {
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

    public static void validateConnected(String id, Set<Long> columns) {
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

    public static Set<String> reachable(PlanetRegionsConfig config, Set<String> allowed) {
        final String startingRegion = config.getStartingRegion();
        
        final Set<String> reached = new HashSet<>();
        if (!allowed.contains(startingRegion))
            return reached;

        final ArrayDeque<String> pending = new ArrayDeque<>();
        pending.add(startingRegion);

        while (!pending.isEmpty()) {
            final String from = pending.removeFirst();
            if (!reached.add(from)) continue;

            for (final String target : config.getRegions().get(from).unlocksRegions()) {
                if (allowed.contains(target) && !reached.contains(target))
                    pending.add(target);
            }
        }

        return reached;
    }
}
