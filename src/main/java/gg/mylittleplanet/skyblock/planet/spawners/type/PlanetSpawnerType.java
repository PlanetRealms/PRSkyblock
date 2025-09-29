package gg.mylittleplanet.skyblock.planet.spawners.type;

import gg.mylittleplanet.skyblock.planet.config.PlanetConfig;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.spawner.PlanetSpawnerTimeReductionUpgradeConfig;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public record PlanetSpawnerType(@NotNull EntityType entityType,
                                int spawnCooldown,
                                int spawnRadius,
                                int activationRadius,
                                int maxStack,
                                int maxNearbyMobs,
                                @NotNull ConfigItemBuilder item) {

    public @NotNull ItemStack toItemStack() {
        return this.item.clone()
                .builder()
                .pdcKey(PlanetSpawnerTypePDC.INSTANCE, this.entityType.name())
                .build();
    }

    public int spawnCooldown(@NotNull PlanetData planetData) {
        final int level = planetData.getSpawnerTimeReductionUpgrade();
        final PlanetConfig planetConfig = planetData.getPlanetConfig();
        final PlanetSpawnerTimeReductionUpgradeConfig upgradeConfig = planetConfig.upgrades().spawnerTimeReductionUpgrades();

        final float multiplier = level == 0 ?
                upgradeConfig.getDefaultCooldownMultiplier() :
                upgradeConfig.get(level).cooldownMultiplier();

        return (int) (this.spawnCooldown * multiplier);
    }
}
