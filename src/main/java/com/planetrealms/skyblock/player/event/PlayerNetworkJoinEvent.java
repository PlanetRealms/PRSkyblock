package com.planetrealms.skyblock.player.event;

import com.planetrealms.skyblock.player.PRPlayer;
import org.jetbrains.annotations.NotNull;

/**
 * Event called when a player joins the whole network, not just changes single server.
 * Meaning this will run only once when player joins the proxy.
 */
public class PlayerNetworkJoinEvent extends PRPlayerEvent {

    public PlayerNetworkJoinEvent(@NotNull PRPlayer prPlayer) {
        super(prPlayer);
    }
}
