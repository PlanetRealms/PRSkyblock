package gg.mylittleplanet.skyblock.proxy.proxy_bound.event.player;

import gg.mylittleplanet.skyblock.annotation.MLPProxyEvent;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerType;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * This event is a proxy-bound one sent when the backend needs to send someone
 * to another server type.
 */
@Getter
@MLPProxyEvent("player_redirect")
public class ProxyPlayerRedirectEvent extends ProxyPlayerEvent {
    private final @NotNull RemoteServerType serverType;
    private final boolean sendToServer;

    public ProxyPlayerRedirectEvent(@NotNull UUID playerId,
                                    @NotNull RemoteServerType serverType,
                                    boolean sendToServer) {
        super(playerId);
        this.serverType = serverType;
        this.sendToServer = sendToServer;
    }
}
