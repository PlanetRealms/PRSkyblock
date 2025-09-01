package gg.mylittleplanet.skyblock.player.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import org.jetbrains.annotations.NotNull;

/**
 * Event called when a player joins the whole network, not just changes single server.
 * Meaning this will run only once when player joins the proxy.
 */
public class PlayerNetworkJoinEvent extends MLPPlayerEvent {

    public PlayerNetworkJoinEvent(@NotNull MLPPlayer mlpPlayer) {
        super(mlpPlayer);
    }
}
