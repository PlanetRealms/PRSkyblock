package gg.mylittleplanet.skyblock.loot.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Getter
public class BlockLootDropEvent extends LootDropEvent {
    private final @NotNull Block block;

    public BlockLootDropEvent(@NotNull MLPPlayer player,
                              @NotNull DropCause dropCause,
                              @NotNull List<@NotNull ItemStack> drops,
                              @NotNull Block block) {
        super(player, dropCause, drops);
        this.block = block;
    }}
