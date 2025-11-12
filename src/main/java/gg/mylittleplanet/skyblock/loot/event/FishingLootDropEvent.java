package gg.mylittleplanet.skyblock.loot.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Getter
public class FishingLootDropEvent extends LootDropEvent {

    public FishingLootDropEvent(@NotNull MLPPlayer player,
                                @NotNull DropCause dropCause,
                                @NotNull List<@NotNull ItemStack> drops) {
        super(player, dropCause, drops);
    }}
