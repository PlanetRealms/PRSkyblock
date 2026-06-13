package com.planetrealms.skyblock.loot.event;

import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Getter
public class FishingLootDropEvent extends LootDropEvent {

    public FishingLootDropEvent(@NotNull PRPlayer player,
                                @NotNull DropCause dropCause,
                                @NotNull List<@NotNull ItemStack> drops) {
        super(player, dropCause, drops);
    }}
