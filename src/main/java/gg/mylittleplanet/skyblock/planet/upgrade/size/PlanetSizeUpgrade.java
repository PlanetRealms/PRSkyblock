package gg.mylittleplanet.skyblock.planet.upgrade.size;

import com.sk89q.worldedit.extent.clipboard.Clipboard;
import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Represents a single upgrade for a planet.
 * Each upgrade is a step in the progression of a planet with a schematic being pasted
 */
public record PlanetSizeUpgrade(@NotNull Clipboard schematic,
                                @NotNull ConfigItemBuilder itemBuilder,
                                @NotNull List<@NotNull ActionRequirement> requirements,
                                @NotNull List<@NotNull String> actionsForInitiator,
                                @NotNull List<@NotNull String> actionsForMembers
) {

    public enum Result {
        SUCCESS,
        REQUIREMENTS_NOT_MET,
        MAX_SIZE_REACHED,
        FAILED_UNEXPECTED
    }

}
