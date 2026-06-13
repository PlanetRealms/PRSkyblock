package com.planetrealms.skyblock.loot.table.requirement.impl;

import com.planetrealms.skyblock.loot.table.requirement.LootRequirement;
import com.planetrealms.toolkit.utils.WGUtils;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
public class RegionLootRequirement extends LootRequirement {
    private final @NotNull String regionName;

    @Override
    public boolean isMet(@NotNull Location location) {
        return WGUtils.getRegionAt(location)
                .map(region -> region.getId().equals(this.regionName))
                .orElse(false);
    }
}
