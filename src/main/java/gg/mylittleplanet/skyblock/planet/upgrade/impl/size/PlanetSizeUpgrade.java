package gg.mylittleplanet.skyblock.planet.upgrade.impl.size;

import com.sk89q.worldedit.extent.clipboard.Clipboard;
import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.bukkit.util.BoundingBox;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Represents a single upgrade for a planet.
 * Each upgrade is a step in the progression of a planet with a schematic being pasted
 */
public record PlanetSizeUpgrade(@NotNull Clipboard schematic,
                                @NotNull BoundingBox boundingBox,
                                @NotNull ConfigItemBuilder itemBuilder,
                                @NotNull List<@NotNull ActionRequirement> requirements,
                                int @NotNull [] progressRequirements,
                                @NotNull List<@NotNull String> actionsForInitiator,
                                @NotNull List<@NotNull String> actionsForMembers
) {
}
