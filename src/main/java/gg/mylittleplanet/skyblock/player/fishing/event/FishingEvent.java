package gg.mylittleplanet.skyblock.player.fishing.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerEvent;
import lombok.Getter;
import org.bukkit.entity.FishHook;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

@Getter
public class FishingEvent extends MLPPlayerEvent {
    private final @NotNull FishHook hook;
    private final @NotNull EquipmentSlot hand;
    private final @NotNull ItemStack fishingRod;

    public FishingEvent(@NotNull MLPPlayer player,
                        @NotNull FishHook hook,
                        @NotNull EquipmentSlot hand,
                        @NotNull ItemStack fishingRod) {
        super(player);
        this.hook = hook;
        this.hand = hand;
        this.fishingRod = fishingRod;
    }
}
