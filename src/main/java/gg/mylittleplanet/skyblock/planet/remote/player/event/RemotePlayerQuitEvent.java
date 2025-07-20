package gg.mylittleplanet.skyblock.planet.remote.player.event;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class RemotePlayerQuitEvent extends RemotePlayerEvent {

    public RemotePlayerQuitEvent(@NotNull UUID playerId) {
        super(playerId);
    }
}
