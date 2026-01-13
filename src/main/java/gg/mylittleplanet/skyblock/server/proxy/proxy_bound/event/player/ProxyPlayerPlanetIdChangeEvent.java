package gg.mylittleplanet.skyblock.server.proxy.proxy_bound.event.player;

import gg.mylittleplanet.skyblock.annotation.MLPProxyEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

@Getter
@MLPProxyEvent("player_planet_id_change")
public class UpstreamPlayerPlanetIdChangeEvent extends ProxyPlayerEvent {
    private final @Nullable UUID newPlanetId;

    public UpstreamPlayerPlanetIdChangeEvent(@NotNull UUID playerId,
                                          @Nullable UUID newPlanetId) {
        super(playerId);
        this.newPlanetId = newPlanetId;
    }
}
