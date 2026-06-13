package com.planetrealms.skyblock.player.event.sell;

import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.event.PRPlayerEvent;
import lombok.Getter;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

@Getter
public class PlayerSellEvent extends PRPlayerEvent {
    private final @NotNull Map<@NotNull ItemStack, @NotNull Integer> worthMap;

    public PlayerSellEvent(@NotNull PRPlayer PRPlayer, @NotNull Map<@NotNull ItemStack, @NotNull Integer> worthMap) {
        super(PRPlayer);
        this.worthMap = worthMap;
    }
}
