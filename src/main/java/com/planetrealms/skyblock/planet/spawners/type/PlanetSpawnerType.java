package com.planetrealms.skyblock.planet.spawners.type;

import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public record PlanetSpawnerType(@NotNull EntityType entityType,
                                int spawnCooldown,
                                int spawnRadius,
                                int maxStack,
                                int maxNearbyMobs,
                                @NotNull ConfigItemBuilder item) {

    public @NotNull ItemStack toItemStack() {
        return this.item.clone()
                .builder()
                .pdcKey(PlanetSpawnerTypePDC.INSTANCE, this.entityType.name())
                .build();
    }

    public int getSpawnCooldown(@NotNull PlanetData planetData) {
        final float multiplier = planetData.getUpgrades().getSpawnerTimeMultiplier();
        return (int) (this.spawnCooldown * multiplier);
    }
}
