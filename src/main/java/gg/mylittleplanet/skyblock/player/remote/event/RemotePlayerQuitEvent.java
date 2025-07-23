package gg.mylittleplanet.skyblock.player.remote.event;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class RemotePlayerQuitEvent extends RemotePlayerEvent {

    public RemotePlayerQuitEvent(@NotNull UUID playerId) {
        super(playerId);
    }
}
