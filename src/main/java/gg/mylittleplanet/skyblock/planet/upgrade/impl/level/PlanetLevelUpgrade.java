package gg.mylittleplanet.skyblock.planet.upgrade.impl.level;

import com.sk89q.worldedit.extent.clipboard.Clipboard;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.bukkit.util.BoundingBox;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

/**
 * Represents a single upgrade for a planet.
 * Each upgrade is a step in the progression of a planet with a schematic being pasted
 */
public record PlanetLevelUpgrade(@NotNull Clipboard schematic,
                                 @NotNull BoundingBox boundingBox,
                                 @NotNull Map<@NotNull PlanetLevelUpgradeStatus, @NotNull ConfigItemBuilder> statusItems,
                                 @NotNull List<@NotNull PlanetLevelRequirement> requirements,
                                 int @NotNull [] progressRequirements,
                                 float @NotNull [] progressIntervals,
                                 @NotNull List<@NotNull String> actionsForInitiator,
                                 @NotNull List<@NotNull String> actionsForMembers
) {
}
