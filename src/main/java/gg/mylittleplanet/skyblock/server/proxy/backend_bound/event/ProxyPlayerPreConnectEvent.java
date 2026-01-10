package gg.mylittleplanet.skyblock.server.proxy.backend_bound.event;

import gg.mylittleplanet.skyblock.annotation.MLPProxyEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

@Getter
@MLPProxyEvent("player_pre_connect")
public class ProxyPlayerPreConnectEvent extends ProxyPlayerConnectionEvent {
    private final @Nullable String previousServer;
    private final @NotNull String targetServer;

    public ProxyPlayerPreConnectEvent(@NotNull UUID playerId,
                                      @NotNull String playerName,
                                      @Nullable String previousServer,
                                      @NotNull String targetServer) {
        super(playerId, playerName);
        this.previousServer = previousServer;
        this.targetServer = targetServer;
    }
}
