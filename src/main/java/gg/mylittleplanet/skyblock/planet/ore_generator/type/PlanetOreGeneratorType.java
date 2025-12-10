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

    /**
     * Create an item stack of this generator, with the PDC.
     * @return Item stack, with PDC included.
     */
    public @NotNull ItemStack toItemStack() {
        return this.item.clone()
                .builder()
                .pdcKey(PlanetOreGeneratorTypePDC.INSTANCE, this.id)
                .build();
    }

    /**
     * Gets the cooldown for this generator. Accounts for upgrades and player attributes.
     * @param planetData Planet data of the generator
     * @param player Player data
     * @return Cooldown of this generator, accounting for upgrades and player attributes.
     */
    public int getCooldown(@NotNull PlanetData planetData, @NotNull MLPPlayer player) {
        final float multiplier = planetData.getUpgrades().getGeneratorCooldownMultiplier();
        final double playerMultiplier = player.getAttributes().getGeneratorTimeMultiplier().getValue().getFinalAmount();

        return (int) (this.cooldown * multiplier * playerMultiplier);
    }
}
