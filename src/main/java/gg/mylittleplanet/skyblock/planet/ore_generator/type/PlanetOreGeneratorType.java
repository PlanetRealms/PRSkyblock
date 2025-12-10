package gg.mylittleplanet.skyblock.planet.ore_generator.type;

import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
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

    public int getCooldown(@NotNull PlanetData planetData, @NotNull MLPPlayer player) {
        final float multiplier = planetData.getUpgrades().getGeneratorCooldownMultiplier();
        final double playerMultiplier = player.getAttributes().getGeneratorTimeMultiplier().getValue().getFinalAmount();

        return (int) (this.cooldown * multiplier * playerMultiplier);
    }
}
