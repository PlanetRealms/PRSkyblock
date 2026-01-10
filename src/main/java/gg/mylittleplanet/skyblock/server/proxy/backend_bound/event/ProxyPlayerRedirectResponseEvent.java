package gg.mylittleplanet.skyblock.server.proxy.backend_bound.event;

import gg.mylittleplanet.skyblock.annotation.MLPProxyEvent;
import gg.mylittleplanet.skyblock.server.proxy.proxy_bound.event.player.ProxyPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

@Getter
@MLPProxyEvent("player_redirect_response")
public class ProxyPlayerRedirectResponseEvent extends ProxyPlayerEvent {
    private final @Nullable String targetServer;

    public ProxyPlayerRedirectResponseEvent(@NotNull UUID playerId, @Nullable String targetServer) {
        super(playerId);
        this.targetServer = targetServer;
    }
}
