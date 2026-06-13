package gg.mylittleplanet.skyblock.loot.table.requirement.impl;

import gg.mylittleplanet.skyblock.loot.table.requirement.LootRequirement;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.block.Biome;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

@RequiredArgsConstructor
public class BiomeLootRequirement extends LootRequirement {
    private final Set<Biome> biomes;

    @Override
    public boolean isMet(@NotNull Location location) {
        return this.biomes.contains(location.getWorld().getBiome(location));
    }
}
