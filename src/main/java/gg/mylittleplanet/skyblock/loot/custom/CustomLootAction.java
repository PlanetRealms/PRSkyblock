package gg.mylittleplanet.skyblock.loot.custom;

import gg.mylittleplanet.skyblock.loot.event.LootDropEvent;
import gg.mylittleplanet.skyblock.loot.table.LootTable;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public record CustomLootAction(@NotNull LootDropEvent.DropCause dropCause,
                               @NotNull Map<@NotNull String, @NotNull LootTable> lootTable) {
}
