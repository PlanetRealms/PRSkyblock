package gg.mylittleplanet.skyblock.proxy.proxy_bound.event.server;

import gg.mylittleplanet.skyblock.annotation.MLPProxyEvent;
import gg.mylittleplanet.skyblock.proxy.ProxyEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

/**
 * This server is sent from the backends to the proxy when a server is shutting down.
 */
@MLPProxyEvent("server_shutdown")
@RequiredArgsConstructor
@Getter
public class ProxyServerShutdownEvent extends ProxyEvent {
    private final @NotNull Set<@NotNull UUID> players;
}
