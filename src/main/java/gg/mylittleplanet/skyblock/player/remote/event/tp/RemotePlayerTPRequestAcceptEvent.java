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
public class RemotePlayerTPRequestAcceptEvent extends RemotePlayerEvent {
    private final @NotNull TPRequest request;
    private final @NotNull String targetServer;

    public RemotePlayerTPRequestAcceptEvent(@NotNull UUID senderId,
                                            @NotNull TPRequest request,
                                            @NotNull String targetServer) {
        super(senderId);
        this.request = request;
        this.targetServer = targetServer;
    }

}
