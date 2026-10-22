package com.planetrealms.skyblock.planet.region;

import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * One immutable region, its outgoing progression links and unlock requirements.
 */
@NotNullByDefault
public record PlanetRegionConfig(
        String id,
        Component displayName,
        PlanetBorder border,
        String borderHologramText,
        @Unmodifiable Set<String> unlocksRegions,
        @Unmodifiable List<PlanetRegionRequirement> requirements,
        int[] progressRequirements,
        float[] progressIntervals,
        @Unmodifiable List<String> actionsForInitiator,
        @Unmodifiable List<String> actionsForMembers,
        @Unmodifiable Map<PlanetRegionLockStatus, ConfigItemBuilder> lockStatusItems,
        @Unmodifiable Set<Material> unlockedMaterials,
        @Unmodifiable Set<String> unlockedSpawners,
        @Unmodifiable Set<String> unlockedGenerators
) {

    public PlanetRegionConfig {
        if (id.isBlank())
            throw new IllegalArgumentException("Region ID cannot be null or blank");
        
        unlocksRegions = Set.copyOf(unlocksRegions);
        requirements = List.copyOf(requirements);
        actionsForInitiator = List.copyOf(actionsForInitiator);
        actionsForMembers = List.copyOf(actionsForMembers);
        lockStatusItems = Map.copyOf(lockStatusItems);
        unlockedMaterials = Set.copyOf(unlockedMaterials);
        unlockedSpawners = Set.copyOf(unlockedSpawners);
        unlockedGenerators = Set.copyOf(unlockedGenerators);
    }
}
