package gg.mylittleplanet.skyblock.player.remote.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Represents an event that is triggered when a remote player quits the server.
 */
@Getter
public class RemotePlayerQuitEvent extends RemotePlayerEvent {
    private final @NotNull MLPPlayer remoteData;

    public RemotePlayerQuitEvent(@NotNull UUID playerId, @NotNull MLPPlayer remoteData) {
        super(playerId);
        this.remoteData = remoteData;
    }
}
