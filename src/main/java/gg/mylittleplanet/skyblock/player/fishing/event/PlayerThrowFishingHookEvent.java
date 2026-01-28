package gg.mylittleplanet.skyblock.player.fishing.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerEvent;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.FishHook;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a player starts fishing.
 */
@Getter
@Setter
public class PlayerThrowFishingHookEvent extends MLPPlayerEvent implements Cancellable {
    private final @NotNull PlayerFishEvent bukkitEvent;
    private final @NotNull FishHook hook;
    private final @NotNull ItemStack rodItem;
    private boolean cancelled = false;

    public PlayerThrowFishingHookEvent(@NotNull MLPPlayer player, @NotNull PlayerFishEvent bukkitEvent) {
        super(player);
        this.bukkitEvent = bukkitEvent;
        this.hook = bukkitEvent.getHook();
        this.rodItem = bukkitEvent.getPlayer().getInventory().getItem(
                bukkitEvent.getHand() == org.bukkit.inventory.EquipmentSlot.HAND
                        ? 0
                        : 1
        );
    }
}
