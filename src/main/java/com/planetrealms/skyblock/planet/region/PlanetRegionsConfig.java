package com.planetrealms.skyblock.planet.region;

import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.skyblock.planet.spawner.type.PlanetSpawnerType;
import com.planetrealms.skyblock.planet.spawner.type.PlanetSpawnerTypePDC;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetProgressionRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetQuestRequirement;
import com.planetrealms.toolkit.pdc.key.IPDCKey;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
@Getter
public final class PlanetRegionsConfig {
    private final String startingRegion;
    private final String netherRegion;
    private final Map<String, PlanetRegionConfig> regions;
    private final Map<String, Map<String, List<BorderContact>>> borderContacts;
    private final Map<String, RegionCenter> regionCenters;
    
    @Unmodifiable
    private final Map<Material, String> unlockedMaterials;
    @Unmodifiable
    private final Map<PlanetSpawnerType, String> unlockedSpawners;

    public PlanetRegionsConfig(String startingRegion, String netherRegion, Map<String, PlanetRegionConfig> regions) {
        this.startingRegion = startingRegion;
        this.netherRegion = netherRegion;
        this.regions = Map.copyOf(regions);
        this.borderContacts = this.validate();
        this.validateQuestReferences();
        this.regionCenters = computeRegionCenters(this.regions);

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
    }

    private void validateQuestReferences() {
        final Set<String> keys = new HashSet<>();
        for (var region : this.regions.values())
            for (var entry : PlanetRegionProgress.entries(region))
                if (!entry.requirement().id().isEmpty()) keys.add(PlanetRegionProgress.challengeKey(region.id(), entry));
        final Map<String, Set<String>> dependencies = new HashMap<>();
        for (var region : this.regions.values()) {
            final Set<String> regionDependencies = new HashSet<>();
            for (var entry : PlanetRegionProgress.entries(region)) {
                final String key = PlanetRegionProgress.challengeKey(region.id(), entry);
                regionDependencies.add(key);
                if (entry.requirement().requirement() instanceof RemotePlanetProgressionRequirement progression) {
                    final boolean quests = progression.getSource() == RemotePlanetProgressionRequirement.Source.COMPLETED_QUESTS;
                    if (!(quests ? keys : this.regions.keySet()).containsAll(progression.getIds()))
                        throw new IllegalArgumentException("Unknown progression reference in " + key);
                    if (quests || progression.getSource() == RemotePlanetProgressionRequirement.Source.REWARDED_REGIONS)
                        dependencies.put(key, progression.getIds());
                }
                if (entry.requirement().requirement() instanceof RemotePlanetQuestRequirement quest) {
                    final var filter = quest.getSpec().filters().get("region");
                    if (filter != null) {
                        final var values = filter.isJsonArray() ? filter.getAsJsonArray().asList() : List.of(filter);
                        for (var value : values)
                            if (!this.regions.containsKey(value.getAsString()))
                                throw new IllegalArgumentException("Unknown region filter in " + key + ": " + value);
                    }
                }
            }
            dependencies.put(region.id(), regionDependencies);
        }
        final Set<String> visited = new HashSet<>();
        for (String key : dependencies.keySet())
            PlanetRegionsConfig.visitQuest(key, dependencies, visited, new HashSet<>());
    }

    private static void visitQuest(String key, Map<String, Set<String>> dependencies, Set<String> visited, Set<String> active) {
        if (visited.contains(key)) return;
        if (!active.add(key)) throw new IllegalArgumentException("Cyclic quest progression: " + key);
        for (String dependency : dependencies.getOrDefault(key, Set.of()))
            PlanetRegionsConfig.visitQuest(dependency, dependencies, visited, active);
        active.remove(key);
        visited.add(key);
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

    /**
     * Resolve the configured region containing a world column. Regions cannot
     * overlap, and their immutable bitset borders make the lookup inexpensive.
     * This intentionally does not check ownership; callers choose what to show.
     */
    public @Nullable PlanetRegionConfig regionAt(int blockX, int blockZ) {
        for (final PlanetRegionConfig region : this.regions.values()) {
            if (region.border().contains(blockX, blockZ))
                return region;
        }
        return null;
    }

    public record RegionCenter(double x, double z) {
    }

    /**
     * Compute centroids once when the planet template loads. The territory
     * inventory can then redraw without walking every region column.
     */
    private static Map<String, RegionCenter> computeRegionCenters(Map<String, PlanetRegionConfig> regions) {
        final Map<String, RegionCenter> centers = new HashMap<>();
        for (final PlanetRegionConfig region : regions.values()) {
            long sumX = 0, sumZ = 0;
            int count = 0;
            for (final long column : region.border().getCells()) {
                sumX += PlanetBorder.x(column);
                sumZ += PlanetBorder.z(column);
                count++;
            }
            centers.put(region.id(), new RegionCenter((double) sumX / count, (double) sumZ / count));
        }
        return Map.copyOf(centers);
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

        final List<PlanetBorder> borders = new ArrayList<>(unlocked.size());
        for (final String id : unlocked) {
            final PlanetRegionConfig region = regions.get(id);
            if (region == null)
                throw new IllegalArgumentException("Unknown saved region: " + id);
            borders.add(region.border());
        }
        return PlanetBorder.fromRegions(borders);
    }
}
