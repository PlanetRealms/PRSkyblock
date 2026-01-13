package gg.mylittleplanet.skyblock.server.proxy.backend_bound.event;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class ProxyPlayerDisconnectEvent extends ProxyPlayerConnectionEvent {
    public ProxyPlayerDisconnectEvent(@NotNull UUID playerId, @NotNull String playerName) {
        super(playerId, playerName);
    }
}
