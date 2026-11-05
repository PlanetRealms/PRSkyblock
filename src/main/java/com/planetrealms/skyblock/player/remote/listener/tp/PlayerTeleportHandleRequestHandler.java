package com.planetrealms.skyblock.player.remote.listener.tp;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.player.remote.communication.tp.PlayerTeleportHandleRequest;
import com.planetrealms.skyblock.player.tp.PlayerTeleportManager;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(PlayerTeleportHandleRequest.class)
public class PlayerTeleportHandleRequestHandler implements RequestHandler<PlayerTeleportHandleRequest, Boolean> {
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();

    @Override
    public @NotNull CompletableFuture<Boolean> handle(@NotNull PlayerTeleportHandleRequest event) {
        try {
            this.teleportManager.addTeleportData(event.getPlayerId(), event.getTeleportData());
            return CompletableFuture.completedFuture(true);
        } catch (Exception ex) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_TP,
                    "Failed to process PlayerTeleportHandleRequest for player: " + event.getPlayerId(),
                    ex
            );
            return CompletableFuture.completedFuture(false);
        }
    }
}
