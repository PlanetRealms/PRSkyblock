package gg.mylittleplanet.skyblock.player.remote.event.tp;

import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerEvent;
import gg.mylittleplanet.skyblock.player.tp.TPRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player sends a teleport request (TPA) to another player
 */
@Getter
public class RemotePlayerTPARequestEvent extends RemotePlayerEvent {
    private final @NotNull TPRequest tpRequest;
    private final @NotNull String targetServer;

    public RemotePlayerTPARequestEvent(@NotNull UUID senderId,
                                       @NotNull TPRequest tpRequest,
                                       @NotNull String targetServer) {
        super(senderId);
        this.tpRequest = tpRequest;
        this.targetServer = targetServer;
    }
}
