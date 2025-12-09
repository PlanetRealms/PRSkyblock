package gg.mylittleplanet.skyblock.player.fishing.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerEvent;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.event.Cancellable;
import org.jetbrains.annotations.NotNull;

// FIXME need to create a task to check for lava!
/**
 * Called when a player starts fishing in lava.
 */
@Getter
@Setter
public class PlayerStartLavaFishingEvent extends MLPPlayerEvent implements Cancellable {
    private boolean cancelled = false;

    public PlayerStartLavaFishingEvent(@NotNull MLPPlayer player) {
        super(player);
    }
}
