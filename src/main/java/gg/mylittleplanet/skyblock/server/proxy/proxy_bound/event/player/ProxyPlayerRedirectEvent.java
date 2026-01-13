package gg.mylittleplanet.skyblock.server.proxy.proxy_bound.event.player;

import gg.mylittleplanet.protocol.ServerType;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public class UpstreamPlayerRedirectRequestEvent extends ProxyPlayerEvent {
    private final @NotNull ServerType serverType;
    private final boolean sendToServer;

    public UpstreamPlayerRedirectRequestEvent(@NotNull UUID playerId,
                                    @NotNull ServerType serverType,
                                    boolean sendToServer) {
        super(playerId);
        this.serverType = serverType;
        this.sendToServer = sendToServer;
    }
}
