package gg.mylittleplanet.skyblock.player.remote.event;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Represents an event that is triggered when a remote player quits the server.
 */
public class RemotePlayerQuitEvent extends RemotePlayerEvent {

    public RemotePlayerQuitEvent(@NotNull UUID playerId) {
        super(playerId);
    }
}
