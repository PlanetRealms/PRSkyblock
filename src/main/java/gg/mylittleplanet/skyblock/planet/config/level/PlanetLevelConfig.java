package gg.mylittleplanet.skyblock.planet.config.level;

import gg.mylittleplanet.skyblock.planet.spawners.type.PlanetSpawnerType;
import gg.mylittleplanet.skyblock.planet.spawners.type.PlanetSpawnerTypeManager;
import gg.mylittleplanet.skyblock.planet.spawners.type.PlanetSpawnerTypePDC;
import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@RequiredArgsConstructor
public class PlanetLevelConfig {
    private static final PlanetSpawnerTypeManager TYPE_MANAGER = INSTANCE.getPlanetSpawnerTypeManager();

    private final @NotNull Map<@NotNull Material, @NotNull Integer> materialMap;
    private final @NotNull Map<@NotNull EntityType, @NotNull Integer> spawnerMap;
    @Getter
    private final @NotNull List<String> lockedLore;

    public int getRequiredLevel(@NotNull Material material, @NotNull ItemMeta meta) {
        final IPDCKey key = PlanetSpawnerTypePDC.INSTANCE;
        if (!key.has(meta))
            return this.materialMap.getOrDefault(material, -1);

        final PlanetSpawnerType type = TYPE_MANAGER.get(key.getString(meta));
        if (type == null)
            return -1;

        return this.spawnerMap.getOrDefault(type.entityType(), -1);
    }
}
