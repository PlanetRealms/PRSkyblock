package gg.mylittleplanet.skyblock.player.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * Event called when an MLPPlayer's data is unloaded.
 */
@Getter
public class MLPPlayerQuitEvent extends MLPPlayerEvent {
    private final boolean switchingServers;

    public MLPPlayerQuitEvent(@NotNull MLPPlayer mlpPlayer, boolean switchingServers) {
        super(mlpPlayer);
        this.switchingServers = switchingServers;
    }
}
