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
import org.jetbrains.annotations.UnknownNullability;
import org.jetbrains.annotations.Unmodifiable;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
@Getter
public final class PlanetRegionsConfig {
    private final String startingRegion;
    private final Map<String, PlanetRegionConfig> regions;
    
    @Unmodifiable
    private final @UnknownNullability Map<Material, String> unlockedMaterials;
    @Unmodifiable
    private final @UnknownNullability Map<PlanetSpawnerType, String> unlockedSpawners;
    @Unmodifiable
    private final @UnknownNullability Map<PlanetOreGeneratorType, String> unlockedGenerators;

    public PlanetRegionsConfig(String startingRegion, Map<String, PlanetRegionConfig> regions) {
        this.startingRegion = startingRegion;
        this.regions = Map.copyOf(regions);
        this.validate();

        this.unlockedMaterials = this.regions.values().stream()
                .flatMap(region -> region.unlockedMaterials().stream()
                        .map(material -> Map.entry(material, region.id()))
                )
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));

        this.unlockedSpawners = this.regions.values().stream()
                .flatMap(region -> region.unlockedSpawners().stream()
                        .map(spawner -> Map.entry(
                                INSTANCE.getPlanetSpawnerTypeManager().getOrThrow(spawner),
                                region.id()
                        ))
                )
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));

        this.unlockedGenerators = this.regions.values().stream()
                .flatMap(region -> region.unlockedGenerators().stream()
                        .map(generator -> Map.entry(
                                INSTANCE.getPlanetOreGeneratorTypeManager().getOrThrow(generator),
                                region.id()
                        ))
                )
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));

    }

    /**
     * Validate relationships across regions. Each PlanetRegionConfig already
     * validates its own fields and border connectivity.
     */
    private void validate() {
        if (!regions.containsKey(startingRegion))
            throw new IllegalArgumentException("Unknown starting region: " + startingRegion);

        final Map<Long, String> ownership = new java.util.HashMap<>();
        for (final var entry : regions.entrySet()) {
            final String id = entry.getKey();
            final PlanetRegionConfig region = entry.getValue();
            if (!id.equals(region.id()))
                throw new IllegalArgumentException(
                        "Region map key " + id + " does not match region ID " + region.id());

            for (final long cell : region.border().getCells()) {
                final String previous = ownership.putIfAbsent(cell, id);
                if (previous != null)
                    throw new IllegalArgumentException(
                            "Overlapping regions " + previous + " and " + id
                                    + " at " + PlanetBorder.x(cell) + "," + PlanetBorder.z(cell));
            }
        }

        for (final var region : regions.values()) {
            for (final String target : region.unlocksRegions()) {
                if (region.id().equals(target) || !regions.containsKey(target))
                    throw new IllegalArgumentException(
                            "Unknown/self unlock link: " + region.id() + " -> " + target);
                if (!adjacent(
                        region.border().getCells(), regions.get(target).border().getCells()))
                    throw new IllegalArgumentException(
                            "Nonadjacent unlock link: " + region.id() + " -> " + target);
            }
        }

        final Set<String> reached = this.reachable(regions.keySet());
        if (reached.size() != regions.size()) {
            final Set<String> missing = new HashSet<>(regions.keySet());
            missing.removeAll(reached);
            throw new IllegalArgumentException("Unreachable regions: " + missing);
        }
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

    private Set<String> reachable(Set<String> allowed) {
        final Set<String> reached = new HashSet<>();
        if (!allowed.contains(startingRegion))
            return reached;

        final ArrayDeque<String> pending = new ArrayDeque<>();
        pending.add(startingRegion);
        while (!pending.isEmpty()) {
            final String from = pending.removeFirst();
            if (!reached.add(from)) continue;

            for (final String target : regions.get(from).unlocksRegions()) {
                if (allowed.contains(target) && !reached.contains(target))
                    pending.add(target);
            }
        }
        return reached;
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

    public boolean canUnlock(Set<String> unlocked, String target) {
        if (unlocked.contains(target) || !regions.containsKey(target))
            return false;

        for (final String id : unlocked) {
            final PlanetRegionConfig source = regions.get(id);
            if (source != null && source.unlocksRegions().contains(target))
                return true;
        }
        return false;
    }

    /**
     * Locking revokes the unlocked status, never the future ability to unlock.
     */
    public boolean canLock(Set<String> unlocked, String target) {
        return !startingRegion.equals(target)
                && regions.containsKey(target)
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

    /**
     * Rebuild once on an unlock or lock; never on PlayerMoveEvent.
     */
    public PlanetBorder border(Set<String> unlocked) {
        if (!unlocked.contains(startingRegion))
            throw new IllegalArgumentException("Starting region is not unlocked");

        final Set<Long> columns = new HashSet<>();
        for (final String id : unlocked) {
            final PlanetRegionConfig region = regions.get(id);
            if (region == null)
                throw new IllegalArgumentException("Unknown saved region: " + id);
            columns.addAll(region.border().getCells());
        }
        return PlanetBorder.fromCells(columns);
    }
}
