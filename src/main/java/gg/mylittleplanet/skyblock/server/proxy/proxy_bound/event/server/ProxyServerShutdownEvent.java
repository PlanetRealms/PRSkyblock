package gg.mylittleplanet.skyblock.server.proxy.proxy_bound.event.server;

import gg.mylittleplanet.skyblock.server.proxy.ProxyEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

@RequiredArgsConstructor
@Getter
public class UpstreamServerShutdownEvent extends ProxyEvent {
    private final @NotNull Set<@NotNull UUID> players;
}
