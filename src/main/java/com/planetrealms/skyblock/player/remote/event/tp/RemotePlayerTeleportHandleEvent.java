package com.planetrealms.skyblock.player.remote.event.tp;

import com.planetrealms.skyblock.player.tp.data.RemoteTeleportData;
import com.planetrealms.toolkit.message_queue.RemoteRPCEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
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
    public @NotNull Type getResponseType() {
        return Boolean.class;
    }
}
