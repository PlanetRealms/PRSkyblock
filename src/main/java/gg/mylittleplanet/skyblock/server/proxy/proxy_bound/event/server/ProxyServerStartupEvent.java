package gg.mylittleplanet.skyblock.server.proxy.proxy_bound.event.server;

import gg.mylittleplanet.skyblock.server.proxy.ProxyEvent;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerData;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
@Getter
public class UpstreamServerStartupEvent extends ProxyEvent {
    private final @NotNull RemoteServerData serverData;

}
