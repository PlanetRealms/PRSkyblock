package com.planetrealms.skyblock.player.event.sell;

import com.planetrealms.skyblock.player.PRPlayer;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class PlayerSellUpdateGUIEvent extends PlayerSellEvent {
    public PlayerSellUpdateGUIEvent(@NotNull PRPlayer prPlayer, @NotNull Map<@NotNull ItemStack, @NotNull Integer> worthMap) {
        super(prPlayer, worthMap);
    }
}
