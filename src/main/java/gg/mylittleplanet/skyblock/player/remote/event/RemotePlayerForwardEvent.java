package gg.mylittleplanet.skyblock.player.remote.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Represents an event that is triggered when a local player is forwarded to a remote server.
 */
@Getter
public class RemotePlayerForwardEvent extends RemotePlayerEvent {
    private final @NotNull MLPPlayer playerData;

    public RemotePlayerForwardEvent(@NotNull UUID playerId, @NotNull MLPPlayer playerData) {
        super(playerId);
        this.playerData = playerData;
    }
}
