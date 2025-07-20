package gg.mylittleplanet.skyblock.planet.remote.player.event;

import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@RequiredArgsConstructor
@Getter
public abstract class RemotePlayerEvent extends RemoteEvent {
    private final @NotNull UUID playerId;
}
