package gg.mylittleplanet.skyblock.planet.upgrade;

import com.sk89q.worldedit.extent.clipboard.Clipboard;
import gg.mylittleplanet.skyblock.planet.requirement.PlanetRequirement;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Represents a single upgrade for a planet.
 * Each upgrade is a step in the progression of a planet with a schematic being pasted
 */
public record PlanetSizeUpgrade(@NotNull Clipboard schematic, @NotNull List<@NotNull PlanetRequirement> requirements) {

    public enum Result {
        SUCCESS,
        FAILED_REQUIREMENTS,
        MAX_SIZE_REACHED,
        FAILED_UNEXPECTED
    }

}
