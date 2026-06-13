package com.planetrealms.skyblock.planet.config.level;

import com.planetrealms.skyblock.planet.spawners.type.PlanetSpawnerType;
import com.planetrealms.skyblock.planet.spawners.type.PlanetSpawnerTypeManager;
import com.planetrealms.skyblock.planet.spawners.type.PlanetSpawnerTypePDC;
import com.planetrealms.toolkit.pdc.key.IPDCKey;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@RequiredArgsConstructor
public class PlanetLevelConfig {
    private static final PlanetSpawnerTypeManager TYPE_MANAGER = INSTANCE.getPlanetSpawnerTypeManager();

    private final @NotNull Map<@NotNull Material, @NotNull Integer> materialMap;
    private final @NotNull Map<@NotNull EntityType, @NotNull Integer> spawnerMap;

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
