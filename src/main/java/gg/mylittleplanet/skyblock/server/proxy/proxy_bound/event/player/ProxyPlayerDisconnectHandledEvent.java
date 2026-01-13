package gg.mylittleplanet.skyblock.server.proxy.proxy_bound.event.player;

import gg.mylittleplanet.skyblock.annotation.MLPProxyEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

@Getter
@MLPProxyEvent("player_disconnect_handled")
public class UpstreamPlayerDisconnectHandledEvent extends ProxyPlayerEvent {
    private final @Nullable UUID lastPlanetId;

    public UpstreamPlayerDisconnectHandledEvent(@NotNull UUID playerId,
                                             @Nullable UUID lastPlanetId) {
        super(playerId);
        this.lastPlanetId = lastPlanetId;
    }
}
