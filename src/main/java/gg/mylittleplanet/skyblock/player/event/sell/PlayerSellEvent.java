package gg.mylittleplanet.skyblock.player.event.sell;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerEvent;
import lombok.Getter;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

@Getter
public class PlayerSellEvent extends MLPPlayerEvent {
    private final @NotNull Map<@NotNull ItemStack, @NotNull Integer> worthMap;

    public PlayerSellEvent(@NotNull MLPPlayer mlpPlayer, @NotNull Map<@NotNull ItemStack, @NotNull Integer> worthMap) {
        super(mlpPlayer);
        this.worthMap = worthMap;
    }
}
