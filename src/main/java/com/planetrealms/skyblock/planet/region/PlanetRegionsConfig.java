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
        System.out.println("CONSTRUCTOREK");
        
        this.startingRegion = startingRegion;
        this.regions = regions;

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

        PlanetRegionsConfigUtils.validate(this);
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
        return Set.copyOf(PlanetRegionsConfigUtils.reachable(this, remaining));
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
