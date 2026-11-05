package com.planetrealms.skyblock.player.remote.communication.tp;

import com.planetrealms.skyblock.player.remote.communication.PlayerRPCRequest;
import com.planetrealms.skyblock.player.tp.data.RemoteTeleportData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * Called when a remote server wants to teleport a player somewhere else.
 */
@Getter
public class PlayerTeleportHandleRequest extends PlayerRPCRequest<Boolean> {
    private final @NotNull RemoteTeleportData<?> teleportData;

    public PlayerTeleportHandleRequest(@NotNull UUID playerId, @NotNull RemoteTeleportData<?> teleportData) {
        super(playerId);
        this.teleportData = teleportData;
    }

    @Override
    public @NotNull Type getResponseType() {
        return Boolean.class;
    }
}
