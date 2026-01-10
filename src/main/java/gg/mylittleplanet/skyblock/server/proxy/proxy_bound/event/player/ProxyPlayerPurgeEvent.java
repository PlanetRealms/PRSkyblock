package gg.mylittleplanet.skyblock.server.proxy.proxy_bound.event.player;

import gg.mylittleplanet.skyblock.annotation.MLPProxyEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@MLPProxyEvent("player_purge")
public class ProxyPlayerPurgeEvent extends ProxyPlayerEvent {
    public ProxyPlayerPurgeEvent(@NotNull UUID playerId) {
        super(playerId);
    }
}
