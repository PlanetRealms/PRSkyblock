package gg.mylittleplanet.skyblock.player.fishing.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerEvent;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Item;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a player successfully catches a fish.
 */
@Getter
@Setter
public class PlayerFishingSuccessEvent extends MLPPlayerEvent implements Cancellable {
    private final @NotNull Item caughtItem;
    private final @NotNull FishHook hook;
    private final @NotNull EquipmentSlot hand;
    private final @NotNull ItemStack fishingRod;
    private int expToDrop;
    private boolean cancelled = false;

    public PlayerFishingSuccessEvent(@NotNull MLPPlayer player,
                                     @NotNull PlayerFishEvent bukkitEvent,
                                     @NotNull Item caughtItem) {
        super(player);
        this.caughtItem = caughtItem;
        this.hand = bukkitEvent.getHand();
        this.fishingRod = player.getOnlinePlayer().getInventory().getItem(hand);
        this.expToDrop = bukkitEvent.getExpToDrop();
        this.hook = bukkitEvent.getHook();
    }
}
