package com.planetrealms.skyblock.player.fishing.event;

import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.event.PRPlayerEvent;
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
public class PlayerThrowFishingHookEvent extends PRPlayerEvent implements Cancellable {
    private final @NotNull PlayerFishEvent bukkitEvent;
    private final @NotNull FishHook hook;
    private final @NotNull ItemStack rodItem;
    private boolean cancelled = false;

    public PlayerThrowFishingHookEvent(@NotNull PRPlayer player, @NotNull PlayerFishEvent bukkitEvent) {
        super(player);
        this.bukkitEvent = bukkitEvent;
        this.hook = bukkitEvent.getHook();
        this.rodItem = bukkitEvent.getPlayer().getInventory().getItem(bukkitEvent.getHand());
    }
}
