package gg.mylittleplanet.skyblock.server.proxy.proxy_bound.event.player;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class UpstreamPlayerPurgeEvent extends ProxyPlayerEvent {
    public UpstreamPlayerPurgeEvent(@NotNull UUID playerId) {
        super(playerId);
    }
}
