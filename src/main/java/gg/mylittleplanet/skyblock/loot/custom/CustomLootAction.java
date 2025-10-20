package gg.mylittleplanet.skyblock.loot.custom;

import gg.mylittleplanet.skyblock.loot.LootTable;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public record CustomLootAction(@NotNull LootActionType actionType,
                               @NotNull Map<@NotNull String, @NotNull LootTable> lootTable) {
}
