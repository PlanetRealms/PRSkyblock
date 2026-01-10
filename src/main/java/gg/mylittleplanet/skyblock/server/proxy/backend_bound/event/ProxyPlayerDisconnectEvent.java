package gg.mylittleplanet.skyblock.server.proxy.backend_bound.event;

import gg.mylittleplanet.skyblock.annotation.MLPProxyEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@MLPProxyEvent("player_disconnect")
public class ProxyPlayerDisconnectEvent extends ProxyPlayerConnectionEvent {
    public ProxyPlayerDisconnectEvent(@NotNull UUID playerId, @NotNull String playerName) {
        super(playerId, playerName);
    }
}
