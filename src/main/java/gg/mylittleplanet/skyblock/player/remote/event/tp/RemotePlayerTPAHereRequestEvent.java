package gg.mylittleplanet.skyblock.player.remote.event.tp;

import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player sends a teleport request (TPA) to another player
 */
@Getter
public class RemotePlayerTPAHereRequestEvent extends RemotePlayerEvent {
    private final @NotNull UUID targetId;
    private final @NotNull String targetServer;

    public RemotePlayerTPAHereRequestEvent(@NotNull UUID senderId,
                                           @NotNull UUID targetId,
                                           @NotNull String targetServer) {
        super(senderId);
        this.targetId = targetId;
        this.targetServer = targetServer;
    }
}
