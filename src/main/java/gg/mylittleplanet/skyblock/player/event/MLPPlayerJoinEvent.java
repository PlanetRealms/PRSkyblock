package gg.mylittleplanet.skyblock.player.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * Event called when an MLPPlayer's data is loaded on player join.
 * Event is called sync!
 */
@Getter
public class MLPPlayerJoinEvent extends MLPPlayerEvent {

    public MLPPlayerJoinEvent(@NotNull MLPPlayer mlpPlayer) {
        super(mlpPlayer);
    }
}
