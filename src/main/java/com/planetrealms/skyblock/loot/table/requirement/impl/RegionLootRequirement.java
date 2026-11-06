package com.planetrealms.skyblock.loot.table.requirement.impl;

import com.planetrealms.skyblock.loot.table.requirement.LootRequirement;
import com.planetrealms.toolkit.utils.WGUtils;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNullByDefault;

@RequiredArgsConstructor
@NotNullByDefault
public class RegionLootRequirement extends LootRequirement {
    private final String regionName;

    @Override
    public boolean isMet(Location location) {
        return WGUtils.getRegionAt(location)
                .map(region -> region.getId().equals(this.regionName))
                .orElse(false);
    }
}
