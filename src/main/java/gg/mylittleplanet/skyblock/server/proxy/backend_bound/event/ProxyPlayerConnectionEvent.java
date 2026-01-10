package gg.mylittleplanet.skyblock.server.proxy.backend_bound.event;

import gg.mylittleplanet.skyblock.server.proxy.ProxyEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@RequiredArgsConstructor
@Getter
public abstract class ProxyPlayerConnectionEvent extends ProxyEvent {
    private final @NotNull UUID playerId;
    private final @NotNull String playerName;
}
