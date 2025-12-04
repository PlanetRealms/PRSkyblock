package gg.mylittleplanet.skyblock.proxy.proxy_bound.event.player;

import gg.mylittleplanet.skyblock.proxy.ProxyEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@RequiredArgsConstructor
@Getter
public abstract class ProxyPlayerEvent extends ProxyEvent {
    private final @NotNull UUID playerId;
}
