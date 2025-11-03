package gg.mylittleplanet.skyblock.proxy.backend_bound.event;

import gg.mylittleplanet.skyblock.annotation.MLPProxyEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event sent to subservers when a player joins the network.
 */
@Getter
@MLPProxyEvent("player_network_join")
public class ProxyPlayerNetworkJoinEvent extends ProxyPlayerConnectionEvent {

    public ProxyPlayerNetworkJoinEvent(@NotNull UUID playerId, @NotNull String playerName) {
        super(playerId, playerName);
    }
}
