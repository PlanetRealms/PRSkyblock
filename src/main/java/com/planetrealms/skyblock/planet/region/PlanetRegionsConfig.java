package com.planetrealms.skyblock.planet.region;

import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.skyblock.planet.generator.type.PlanetOreGeneratorType;
import com.planetrealms.skyblock.planet.spawner.type.PlanetSpawnerType;
import com.planetrealms.skyblock.planet.spawner.type.PlanetSpawnerTypePDC;
import com.planetrealms.toolkit.pdc.key.IPDCKey;
import lombok.AccessLevel;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnknownNullability;
import org.jetbrains.annotations.Unmodifiable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
@Getter
public final class PlanetRegionsConfig {
    private static final int MAX_CACHED_BORDERS = 16;

    private final String startingRegion;
    private final Map<String, PlanetRegionConfig> regions;
    private final Map<String, Map<String, List<BorderContact>>> borderContacts;

    // A template is shared by many planets. Cache only a few immutable region
    // combinations so common progression states reuse their collision outline.
    @Getter(AccessLevel.NONE)
    private final Map<Set<String>, PlanetBorder> cachedBorders = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Set<String>, PlanetBorder> eldest) {
            return this.size() > MAX_CACHED_BORDERS;
        }
    };
    
    @Unmodifiable
    private final @UnknownNullability Map<Material, String> unlockedMaterials;
    @Unmodifiable
    private final @UnknownNullability Map<PlanetSpawnerType, String> unlockedSpawners;
    @Unmodifiable
    private final @UnknownNullability Map<PlanetOreGeneratorType, String> unlockedGenerators;

    public PlanetRegionsConfig(String startingRegion, Map<String, PlanetRegionConfig> regions) {
        this.startingRegion = startingRegion;
        this.regions = Map.copyOf(regions);
        this.borderContacts = this.validate();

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
    private Map<String, Map<String, List<BorderContact>>> validate() {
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

        // Shared contact points depend only on the template, not on the
        // planet's unlocked set. Precalculate once at config load.
        final Map<String, Map<String, List<BorderContact>>> contacts = new HashMap<>();
        for (final var region : regions.values()) {
            final Map<String, List<BorderContact>> targets = new HashMap<>();
            for (final String target : region.unlocksRegions()) {
                if (region.id().equals(target) || !regions.containsKey(target))
                    throw new IllegalArgumentException(
                            "Unknown/self unlock link: " + region.id() + " -> " + target);

                final List<BorderContact> edges = findContacts(
                        region.border(), regions.get(target).border()
                );
                if (edges.isEmpty())
                    throw new IllegalArgumentException(
                            "Nonadjacent unlock link: " + region.id() + " -> " + target);
                targets.put(target, List.copyOf(edges));
            }
            contacts.put(region.id(), Map.copyOf(targets));
        }

        final Set<String> reached = this.reachable(regions.keySet());
        if (reached.size() != regions.size()) {
            final Set<String> missing = new HashSet<>(regions.keySet());
            missing.removeAll(reached);
            throw new IllegalArgumentException("Unreachable regions: " + missing);
        }
        return Map.copyOf(contacts);
    }

    private static List<BorderContact> findContacts(PlanetBorder owned, PlanetBorder locked) {
        final List<BorderContact> result = new ArrayList<>();
        for (final long cell : owned.getCells()) {
            final int x = PlanetBorder.x(cell), z = PlanetBorder.z(cell);
            if (locked.contains(x + 1, z))
                result.add(new BorderContact(x + 1, z + 0.5, -1, 0));
            if (locked.contains(x - 1, z))
                result.add(new BorderContact(x, z + 0.5, 1, 0));
            if (locked.contains(x, z + 1))
                result.add(new BorderContact(x + 0.5, z + 1, 0, -1));
            if (locked.contains(x, z - 1))
                result.add(new BorderContact(x + 0.5, z, 0, 1));
        }
        return result;
    }

    public List<BorderContact> getBorderContacts(String from, String to) {
        return this.borderContacts.getOrDefault(from, Map.of()).getOrDefault(to, List.of());
    }

    public record BorderContact(double x, double z, int insideX, int insideZ) {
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
     * Reuse immutable outlines for common unlocked-region combinations across
     * planets using this template. The bounded cache avoids repeated BitSet
     * unions and outline reconstruction without retaining every progression
     * combination indefinitely.
     */
    public PlanetBorder border(Set<String> unlocked) {
        if (!unlocked.contains(startingRegion))
            throw new IllegalArgumentException("Starting region is not unlocked");

        // A single region already owns its immutable border and outline.
        if (unlocked.size() == 1)
            return this.regions.get(startingRegion).border();

        synchronized (this.cachedBorders) {
            final PlanetBorder cached = this.cachedBorders.get(unlocked);
            if (cached != null) return cached;
        }

        // Freeze the key before building, so a caller-owned mutable Set can
        // never invalidate the cache's keys.
        final Set<String> snapshot = Set.copyOf(unlocked);
        final List<PlanetBorder> borders = new ArrayList<>(snapshot.size());
        for (final String id : snapshot) {
            final PlanetRegionConfig region = regions.get(id);
            if (region == null)
                throw new IllegalArgumentException("Unknown saved region: " + id);
            borders.add(region.border());
        }

        // Build outside the lock to keep separate planets from blocking one
        // another while calculating larger outlines.
        final PlanetBorder built = PlanetBorder.fromRegions(borders);
        synchronized (this.cachedBorders) {
            final PlanetBorder existing = this.cachedBorders.get(snapshot);
            if (existing != null) return existing;
            this.cachedBorders.put(snapshot, built);
            return built;
        }
    }
}
