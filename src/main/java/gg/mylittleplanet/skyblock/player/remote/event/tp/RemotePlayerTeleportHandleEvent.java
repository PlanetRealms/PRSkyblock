package gg.mylittleplanet.skyblock.player.remote.event.tp;

import gg.mylittleplanet.skyblock.player.tp.data.RemoteTeleportData;
import gg.mylittleplanet.toolkit.message_queue.RemoteRPCEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Called when a remote server wants to teleport a player somewhere else.
 */
@Getter
@RequiredArgsConstructor
public class RemotePlayerTeleportHandleEvent extends RemoteRPCEvent<Boolean> {
    private final @NotNull UUID playerId;
    private final @NotNull RemoteTeleportData<?> teleportData;

    @Override
    public @NotNull Class<Boolean> getResponseType() {
        return Boolean.class;
    }
}
