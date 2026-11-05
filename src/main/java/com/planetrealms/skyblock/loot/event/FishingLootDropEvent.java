package com.planetrealms.skyblock.loot.event;

import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;

@Getter
@NotNullByDefault
public class FishingLootDropEvent extends LootDropEvent {

    public FishingLootDropEvent(PRPlayer player,
                                DropCause dropCause,
                                List<ItemStack> drops) {
        super(player, dropCause, drops);
    }}
