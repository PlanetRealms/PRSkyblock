package com.planetrealms.skyblock.planet.ore_generator.type;

import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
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

    public int getCooldown(@NotNull PlanetData planetData, @NotNull PRPlayer player) {
        final float multiplier = planetData.getUpgrades().getGeneratorCooldownMultiplier();
        final double playerMultiplier = player.getAttributes().getGeneratorTimeMultiplier().getValue().getFinalAmount();

        return (int) (this.cooldown * multiplier * playerMultiplier);
    }
}
