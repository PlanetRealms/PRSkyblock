package com.planetrealms.skyblock.planet.region;

import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.skyblock.planet.generator.type.PlanetOreGeneratorType;
import com.planetrealms.skyblock.planet.spawner.type.PlanetSpawnerType;
import com.planetrealms.skyblock.planet.spawner.type.PlanetSpawnerTypePDC;
import com.planetrealms.toolkit.pdc.key.IPDCKey;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.*;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Immutable template region graph compatible with PRRegionTool's JSON export.
 *
 * <p>Columns are exclusively owned by one region. Adjacency is physical,
 * while directed unlock links control gameplay progression independently.</p>
 */
@NotNullByDefault
public final class PlanetRegionsConfig {
    @Getter
    private final String startingRegion;
    @Getter
    @Unmodifiable
    private final Map<String, PlanetRegion> regions;
    @Unmodifiable
    private final Map<Material, String> unlockedMaterials;
    @Unmodifiable
    private final Map<PlanetSpawnerType, String> unlockedSpawners;
    @Unmodifiable
    private final Map<PlanetOreGeneratorType, String> unlockedGenerators;

    public PlanetRegionsConfig(String startingRegion, @Unmodifiable Map<String, PlanetRegion> regions) {
        regions = Map.copyOf(regions);
        this.startingRegion = startingRegion;
        this.regions = regions;

        this.unlockedMaterials = regions.values().stream()
                .flatMap(region -> region.unlockedMaterials().stream()
                        .map(material -> Map.entry(material, region.id()))
                )
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));

        this.unlockedSpawners = regions.values().stream()
                .flatMap(region -> region.unlockedSpawners().stream()
                        .map(spawner -> Map.entry(
                                INSTANCE.getPlanetSpawnerTypeManager().getOrThrow(spawner),
                                region.id()
                        ))
                )
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));

        this.unlockedGenerators = regions.values().stream()
                .flatMap(region -> region.unlockedGenerators().stream()
                        .map(generator -> Map.entry(
                                INSTANCE.getPlanetOreGeneratorTypeManager().getOrThrow(generator),
                                region.id()
                        ))
                )
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));
    }


    /**
     * Get the required region ID for a given material and item meta.
     * If the item meta has a spawner type, it will take precedence over the material map.
     *
     * @param material The material of the item.
     * @param meta     The item meta of the item.
     * @return The required region ID, or null if there is no requirement.
     */
    public @Nullable String getRequiredRegion(Material material, ItemMeta meta) {
        final IPDCKey key = PlanetSpawnerTypePDC.INSTANCE;

        final String metaValue = key.getString(meta);
        if (metaValue == null)
            return this.unlockedMaterials.get(material);

        final PlanetSpawnerType type = INSTANCE.getPlanetSpawnerTypeManager().get(metaValue);
        if (type != null)
            return this.unlockedSpawners.get(type);

        final PlanetOreGeneratorType generatorType = INSTANCE.getPlanetOreGeneratorTypeManager().get(metaValue);
        if (generatorType != null)
            return this.unlockedGenerators.get(generatorType);

        return null;
    }

    /**
     * Validate the entire layout, not only individual region polygons.
     */
    public void validate() {
        if (!this.regions.containsKey(this.startingRegion))
            throw new IllegalArgumentException("Unknown starting region: " + this.startingRegion);

        final Map<Long, String> ownership = new HashMap<>();
        for (final var entry : this.regions.entrySet()) {
            final String id = entry.getKey();
            final PlanetRegion region = entry.getValue();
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

        for (final var entry : this.regions.entrySet()) {
            final String from = entry.getKey();
            for (final String target : entry.getValue().unlocksRegions()) {
                if (from.equals(target) || !this.regions.containsKey(target))
                    throw new IllegalArgumentException("Unknown/self unlock link: " + from + " -> " + target);
                if (!adjacent(entry.getValue().border().getCells(), this.regions.get(target).border().getCells()))
                    throw new IllegalArgumentException("Nonadjacent unlock link: " + from + " -> " + target);
            }
        }

        final Set<String> reached = this.reachable(this.regions.keySet());

        if (reached.size() != this.regions.size()) {
            final Set<String> unreachable = new HashSet<>(this.regions.keySet());
            unreachable.removeAll(reached);
            throw new IllegalArgumentException("Unreachable regionsConfig: " + unreachable);
        }
    }

    public boolean canUnlock(Set<String> unlocked, String target) {
        if (unlocked.contains(target) || !this.regions.containsKey(target))
            return false;

        for (final String id : unlocked) {
            final PlanetRegion source = this.regions.get(id);
            if (source != null && source.unlocksRegions().contains(target))
                return true;
        }
        return false;
    }

    /**
     * Locking revokes the unlocked status, never the future ability to unlock.
     */
    public boolean canLock(Set<String> unlocked, String target) {
        return !this.startingRegion.equals(target)
                && this.regions.containsKey(target)
                && unlocked.contains(target);
    }

    /**
     * Return the new unlocked set after revoking a region. Regions no longer
     * reachable from spawn are also revoked; alternative paths are preserved.
     */
    public Set<String> regionsRemainingAfterLock(
            Set<String> unlocked,
            String target
    ) {
        if (!this.canLock(unlocked, target))
            return Set.copyOf(unlocked);

        final Set<String> remaining = new HashSet<>(unlocked);
        remaining.remove(target);
        return Set.copyOf(this.reachable(remaining));
    }

    private Set<String> reachable(Set<String> allowed) {
        final Set<String> reached = new HashSet<>();
        if (!allowed.contains(this.startingRegion))
            return reached;

        final ArrayDeque<String> pending = new ArrayDeque<>();
        pending.add(this.startingRegion);

        while (!pending.isEmpty()) {
            final String from = pending.removeFirst();
            if (!reached.add(from)) continue;

            for (final String target : this.regions.get(from).unlocksRegions()) {
                if (allowed.contains(target) && !reached.contains(target))
                    pending.add(target);
            }
        }

        return reached;
    }

    /**
     * Rebuild once on an unlock or lock; never on PlayerMoveEvent.
     */
    public PlanetBorder border(Set<String> unlocked) {
        if (!unlocked.contains(this.startingRegion))
            throw new IllegalArgumentException("Starting region is not unlocked");

        final Set<Long> columns = new HashSet<>();
        for (final String id : unlocked) {
            final PlanetRegion region = this.regions.get(id);
            if (region == null)
                throw new IllegalArgumentException("Unknown saved region: " + id);
            columns.addAll(region.border().getCells());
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
