package gg.mylittleplanet.skyblock.player.remote.event.tp;

import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerEvent;
import gg.mylittleplanet.skyblock.player.tp.data.RemoteTeleportData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Called when a remote server wants to teleport a player somewhere else.
 */
@Getter
public class RemotePlayerTeleportHandleEvent extends RemotePlayerEvent {
    private final @NotNull RemoteTeleportData<?> teleportData;

    public RemotePlayerTeleportHandleEvent(@NotNull UUID playerId,
                                           @NotNull RemoteTeleportData<?> teleportData) {
        super(playerId);
        this.teleportData = teleportData;
    }
}
