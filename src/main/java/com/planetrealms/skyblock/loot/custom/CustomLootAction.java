package com.planetrealms.skyblock.loot.custom;

import com.planetrealms.skyblock.loot.event.LootDropEvent;
import com.planetrealms.skyblock.loot.table.LootTable;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Map;

@NotNullByDefault
public record CustomLootAction(
        LootDropEvent.DropCause dropCause,
        Map<String, LootTable> lootTable
) {
}
