package gg.mylittleplanet.skyblock.player.fishing.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerFishEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a player starts fishing.
 */
@Getter
@Setter
public class PlayerThrowFishingHookEvent extends FishingEvent implements Cancellable {
    private final @NotNull PlayerFishEvent bukkitEvent;
    private boolean cancelled = false;

    public PlayerThrowFishingHookEvent(@NotNull MLPPlayer player, @NotNull PlayerFishEvent bukkitEvent) {
        super(
                player,
                bukkitEvent.getHook(),
                bukkitEvent.getHand(),
                bukkitEvent.getPlayer().getInventory().getItem(bukkitEvent.getHand() == org.bukkit.inventory.EquipmentSlot.HAND ? 0 : 1)
        );
        this.bukkitEvent = bukkitEvent;
    }
}
