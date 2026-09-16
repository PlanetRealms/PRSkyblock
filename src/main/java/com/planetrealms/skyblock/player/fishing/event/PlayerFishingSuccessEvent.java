package com.planetrealms.skyblock.player.fishing.event;

import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.fishing.FishHookInstance;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.event.Cancellable;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a player successfully catches a fish.
 */
@Getter
@Setter
public class PlayerFishingSuccessEvent extends FishingEvent implements Cancellable {
    private boolean cancelled = false;

    public PlayerFishingSuccessEvent(@NotNull PRPlayer player,
                                     @NotNull FishHookInstance fishHookInstance) {
        super(
                player,
                fishHookInstance
        );
    }
}
