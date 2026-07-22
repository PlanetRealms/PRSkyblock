package com.planetrealms.skyblock.player.remote.event.tp;

import com.planetrealms.skyblock.player.remote.event.RemotePlayerRPCEvent;
import com.planetrealms.skyblock.player.tp.data.RemoteTeleportData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * Called when a remote server wants to teleport a player somewhere else.
 */
@Getter
public class RemotePlayerTeleportHandleEvent extends RemotePlayerRPCEvent<Boolean> {
    private final @NotNull RemoteTeleportData<?> teleportData;

    public RemotePlayerTeleportHandleEvent(@NotNull UUID playerId, @NotNull RemoteTeleportData<?> teleportData) {
        super(playerId);
        this.teleportData = teleportData;
    }

    @Override
    public @NotNull Type getResponseType() {
        return Boolean.class;
    }
}
