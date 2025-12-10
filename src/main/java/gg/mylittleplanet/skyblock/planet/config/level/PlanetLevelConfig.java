package gg.mylittleplanet.skyblock.planet.config.level;

import com.google.common.collect.Multimap;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

/**
 * This class is necessary because I need mappings for level -> material, and vice versa.
 * But BiMap doesn't allow for duplicates.
 */
// FIXME add a way to distinguish spawners
@RequiredArgsConstructor
public class PlanetLevelConfig {
    private final @NotNull Multimap<@NotNull Integer, @NotNull Material> levelMap;
    private final @NotNull Map<@NotNull Material, @NotNull Integer> materialMap;
    @Getter
    private final @NotNull List<String> lockedLore;

    /**
     * Gets the required level for a material.
     * @param material Material to check
     * @return Required level, -1 if not found
     */
    public int getRequiredLevel(@NotNull Material material) {
        return this.materialMap.getOrDefault(material, -1);
    }
}
