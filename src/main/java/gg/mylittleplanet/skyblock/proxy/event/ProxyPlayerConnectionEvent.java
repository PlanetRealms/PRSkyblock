package gg.mylittleplanet.skyblock.proxy.event;

import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@RequiredArgsConstructor
@Getter
public abstract class ProxyPlayerConnectionEvent extends RemoteEvent {

    private final @NotNull UUID playerId;
    private final @NotNull String playerName;
}
