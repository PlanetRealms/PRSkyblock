package gg.mylittleplanet.skyblock.player.event.sell;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class PlayerSellUpdateGUIEvent extends PlayerSellEvent {
    public PlayerSellUpdateGUIEvent(@NotNull MLPPlayer mlpPlayer, @NotNull Map<@NotNull ItemStack, @NotNull Integer> worthMap) {
        super(mlpPlayer, worthMap);
    }
}
