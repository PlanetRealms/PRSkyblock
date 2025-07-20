package gg.mylittleplanet.skyblock.planet.remote.player.event;

import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
@Getter
public abstract class RemotePlayerEvent extends RemoteEvent {
    private final @NotNull MLPPlayer player;
}
