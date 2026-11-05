package com.planetrealms.skyblock.loot.event;

import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;

@Getter
@NotNullByDefault
public class BlockLootDropEvent extends LootDropEvent {
    private final Block block;

    public BlockLootDropEvent(PRPlayer player,
                              DropCause dropCause,
                              List<ItemStack> drops,
                              Block block) {
        super(player, dropCause, drops);
        this.block = block;
    }}
