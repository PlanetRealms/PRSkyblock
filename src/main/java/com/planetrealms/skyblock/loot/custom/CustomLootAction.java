package com.planetrealms.skyblock.loot.custom;

import com.planetrealms.skyblock.loot.event.LootDropEvent;
import com.planetrealms.skyblock.loot.table.LootTable;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public record CustomLootAction(@NotNull LootDropEvent.DropCause dropCause,
                               @NotNull Map<@NotNull String, @NotNull LootTable> lootTable) {
}
