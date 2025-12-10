package gg.mylittleplanet.skyblock.planet.spawners.type;

import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public record PlanetSpawnerType(@NotNull EntityType entityType,
                                int spawnCooldown,
                                int spawnRadius,
                                int maxStack,
                                int maxNearbyMobs,
                                @NotNull ConfigItemBuilder item) {

    /**
     * Get an item stack of this spawner.
     * @return Item stack of the spawner, including PDC.
     */
    public @NotNull ItemStack toItemStack() {
        return this.item.clone()
                .builder()
                .pdcKey(PlanetSpawnerTypePDC.INSTANCE, this.entityType.name())
                .build();
    }

    /**
     * Gets the cooldown for this spawner. Accounts for upgrades.
     * @param planetData Planet data of the generator
     * @return Cooldown of this spawner, accounting for upgrades.
     */
    public int getSpawnCooldown(@NotNull PlanetData planetData) {
        final float multiplier = planetData.getUpgrades().getSpawnerTimeMultiplier();
        return (int) (this.spawnCooldown * multiplier);
    }
}
