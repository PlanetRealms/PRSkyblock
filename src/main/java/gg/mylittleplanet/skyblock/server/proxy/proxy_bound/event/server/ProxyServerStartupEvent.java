package gg.mylittleplanet.skyblock.server.proxy.proxy_bound.event.server;

import gg.mylittleplanet.skyblock.annotation.MLPProxyEvent;
import gg.mylittleplanet.skyblock.server.proxy.ProxyEvent;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerData;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@MLPProxyEvent("server_startup")
@RequiredArgsConstructor
@Getter
public class UpstreamServerStartupEvent extends ProxyEvent {
    private final @NotNull RemoteServerData serverData;

}
