package gg.mylittleplanet.skyblock.player.remote.event.tp;

import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player sends a teleport request (TPA) to another player
 */
@Getter
public class RemotePlayerTPRequestAcceptEvent extends RemotePlayerEvent {
    private final @NotNull UUID requestSenderId;
    private final @NotNull String targetServer;

    public RemotePlayerTPRequestAcceptEvent(@NotNull UUID senderId,
                                            @NotNull UUID requestSenderId,
                                            @NotNull String targetServer) {
        super(senderId);
        this.requestSenderId = requestSenderId;
        this.targetServer = targetServer;
    }
}
