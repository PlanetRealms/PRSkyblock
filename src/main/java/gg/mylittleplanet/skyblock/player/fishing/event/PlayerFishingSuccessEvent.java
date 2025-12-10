package gg.mylittleplanet.skyblock.player.fishing.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Item;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a player successfully catches a fish.
 */
@Getter
@Setter
public class PlayerFishingSuccessEvent extends FishingEvent implements Cancellable {
    private final @NotNull Item caughtItem;
    private int expToDrop;
    private boolean cancelled = false;

    public PlayerFishingSuccessEvent(@NotNull MLPPlayer player,
                                     @NotNull PlayerFishEvent bukkitEvent,
                                     @NotNull Item caughtItem) {
        super(
                player,
                bukkitEvent.getHook(),
                bukkitEvent.getHand(),
                bukkitEvent.getPlayer().getInventory().getItem(bukkitEvent.getHand() == EquipmentSlot.HAND ? 0 : 1)
        );
        this.caughtItem = caughtItem;
        this.expToDrop = bukkitEvent.getExpToDrop();
    }
}
