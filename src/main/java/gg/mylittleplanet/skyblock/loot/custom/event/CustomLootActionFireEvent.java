package gg.mylittleplanet.skyblock.loot.custom.event;

import gg.mylittleplanet.skyblock.loot.LootTable;
import gg.mylittleplanet.skyblock.loot.custom.LootActionType;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class CustomLootActionFireEvent extends MLPPlayerEvent {
    private final @NotNull LootActionType actionType;
    private final @NotNull String key;
    private final @NotNull LootTable lootTable;

    public CustomLootActionFireEvent(@NotNull MLPPlayer player, @NotNull LootActionType actionType, @NotNull String key, @NotNull LootTable lootTable) {
        super(player);
        this.actionType = actionType;
        this.key = key;
        this.lootTable = lootTable;
    }
}
