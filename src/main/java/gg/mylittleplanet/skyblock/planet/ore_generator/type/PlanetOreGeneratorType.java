package gg.mylittleplanet.skyblock.planet.ore_generator.type;

import gg.mylittleplanet.skyblock.planet.config.PlanetConfig;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.generator.PlanetGeneratorCooldownReductionUpgradeConfig;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public record PlanetOreGeneratorType(@NotNull String id,
                                     @NotNull Material material,
                                     @NotNull Material cooldownMaterial,
                                     @NotNull Material dropMaterial,
                                     int cooldown,
                                     @NotNull ConfigItemBuilder item) {

    public @NotNull ItemStack toItemStack() {
        return this.item.clone()
                .builder()
                .pdcKey(PlanetOreGeneratorTypePDC.INSTANCE, this.id)
                .build();
    }

    public int cooldown(@NotNull PlanetData planetData) {
        final int level = planetData.getGeneratorCooldownReductionUpgrade();
        final PlanetConfig planetConfig = planetData.getPlanetConfig();
        final PlanetGeneratorCooldownReductionUpgradeConfig upgradeConfig = planetConfig.upgrades().generatorCooldownReductionUpgrades();

        final float multiplier = level == 0 ?
                upgradeConfig.getDefaultCooldownMultiplier() :
                upgradeConfig.get(level).cooldownMultiplier();

        return (int) (this.cooldown * multiplier);
    }
}
