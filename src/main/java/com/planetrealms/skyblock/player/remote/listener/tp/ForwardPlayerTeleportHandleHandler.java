package com.planetrealms.skyblock.player.remote.listener.tp;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.player.remote.event.tp.ForwardPlayerTeleportHandleEvent;
import com.planetrealms.skyblock.player.tp.PlayerTeleportManager;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(ForwardPlayerTeleportHandleEvent.class)
public class ForwardPlayerTeleportHandleHandler implements RequestHandler<ForwardPlayerTeleportHandleEvent, Boolean> {
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();

    @Override
    public @NotNull CompletableFuture<Boolean> handle(@NotNull ForwardPlayerTeleportHandleEvent event) {
        try {
            this.teleportManager.addTeleportData(event.getPlayerId(), event.getTeleportData());
            return CompletableFuture.completedFuture(true);
        } catch (Exception ex) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_TP,
                    "Failed to process ForwardPlayerTeleportHandleEvent for player: " + event.getPlayerId(),
                    ex
            );
            return CompletableFuture.completedFuture(false);
        }
    }
}
