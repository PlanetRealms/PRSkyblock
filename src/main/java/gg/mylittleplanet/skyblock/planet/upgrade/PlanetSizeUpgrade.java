package gg.mylittleplanet.skyblock.planet.upgrade;

import com.sk89q.worldedit.extent.clipboard.Clipboard;
import org.jetbrains.annotations.NotNull;

/**
 * Represents a single upgrade for a planet.
 * Each upgrade is a step in the progression of a planet with a schematic being pasted
 */
public record PlanetSizeUpgrade(@NotNull Clipboard schematic) {
}
