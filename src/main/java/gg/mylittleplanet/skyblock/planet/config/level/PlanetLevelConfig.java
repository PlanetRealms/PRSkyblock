package gg.mylittleplanet.skyblock.planet.config.level;

import com.google.common.collect.Multimap;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

// FIXME add a way to distinguish spawners
@RequiredArgsConstructor
public class PlanetLevelConfig {
    private final @NotNull Multimap<@NotNull Integer, @NotNull Material> levelMap;
    private final @NotNull Map<@NotNull Material, @NotNull Integer> materialMap;
    @Getter
    private final @NotNull List<String> lockedLore;

    public int getRequiredLevel(@NotNull Material material) {
        return this.materialMap.getOrDefault(material, -1);
    }
}
