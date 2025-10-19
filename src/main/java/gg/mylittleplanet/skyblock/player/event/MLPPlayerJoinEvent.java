package gg.mylittleplanet.skyblock.player.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * Event called when an MLPPlayer's data is loaded on player join.
 */
@Getter
public class MLPPlayerJoinEvent extends MLPPlayerEvent {
    private final boolean firstJoin;

    public MLPPlayerJoinEvent(@NotNull MLPPlayer mlpPlayer, boolean firstJoin) {
        super(mlpPlayer);
        this.firstJoin = firstJoin;
    }
}
