package gg.mylittleplanet.skyblock.server.proxy.proxy_bound.event.player;

import gg.mylittleplanet.skyblock.annotation.MLPProxyEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@MLPProxyEvent("player_purge")
public class UpstreamPlayerPurgeEvent extends ProxyPlayerEvent {
    public UpstreamPlayerPurgeEvent(@NotNull UUID playerId) {
        super(playerId);
    }
}
