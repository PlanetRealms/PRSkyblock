package com.planetrealms.skyblock.player.fishing.event;

import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.fishing.FishHookInstance;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Item;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerFishEvent;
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

    public PlayerFishingSuccessEvent(@NotNull PRPlayer player,
                                     @NotNull FishHookInstance fishHookInstance,
                                     @NotNull PlayerFishEvent bukkitEvent,
                                     @NotNull Item caughtItem) {
        super(
                player,
                fishHookInstance
        );
        this.caughtItem = caughtItem;
        this.expToDrop = bukkitEvent.getExpToDrop();
    }
}
