package com.planetrealms.skyblock.loot.event;

import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Getter
public class BlockLootDropEvent extends LootDropEvent {
    private final @NotNull Block block;

    public BlockLootDropEvent(@NotNull PRPlayer player,
                              @NotNull DropCause dropCause,
                              @NotNull List<@NotNull ItemStack> drops,
                              @NotNull Block block) {
        super(player, dropCause, drops);
        this.block = block;
    }}
