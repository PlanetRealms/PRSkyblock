package gg.mylittleplanet.skyblock.server.proxy.proxy_bound.event.player;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

@Getter
public class UpstreamPlayerDisconnectHandledEvent extends ProxyPlayerEvent {
    private final @Nullable UUID lastPlanetId;

    public UpstreamPlayerDisconnectHandledEvent(@NotNull UUID playerId,
                                             @Nullable UUID lastPlanetId) {
        super(playerId);
        this.lastPlanetId = lastPlanetId;
    }
}
