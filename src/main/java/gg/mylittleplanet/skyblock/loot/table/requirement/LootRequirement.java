package gg.mylittleplanet.skyblock.loot.table.requirement;

import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
public abstract class LootRequirement {

    public abstract boolean isMet(@NotNull Location location);
}
