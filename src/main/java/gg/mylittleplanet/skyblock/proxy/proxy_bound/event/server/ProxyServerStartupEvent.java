package gg.mylittleplanet.skyblock.proxy.proxy_bound.event.server;

import gg.mylittleplanet.skyblock.annotation.MLPProxyEvent;
import gg.mylittleplanet.skyblock.proxy.ProxyEvent;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerData;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * This server is sent from the backends to the proxy when a server is starting.
 */
@MLPProxyEvent("server_startup")
@RequiredArgsConstructor
@Getter
public class ProxyServerStartupEvent extends ProxyEvent {
    private final @NotNull RemoteServerData serverData;

}
