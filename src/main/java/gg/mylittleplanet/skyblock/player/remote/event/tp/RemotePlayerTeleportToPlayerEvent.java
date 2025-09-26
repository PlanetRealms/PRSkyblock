package gg.mylittleplanet.skyblock.player.remote.event.tp;

import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Called when a remote player should be teleported to a specific player.
 * This event is typically posted to a remote server via the {@link RemotePlayerData}
 * and handled there to perform the actual teleportation.
 */
@Getter
public class RemotePlayerTeleportToPlayerEvent extends RemotePlayerEvent {
    private final @NotNull UUID targetId;

    public RemotePlayerTeleportToPlayerEvent(@NotNull UUID playerId, @NotNull UUID targetId) {
        super(playerId);
        this.targetId = targetId;
    }
}
