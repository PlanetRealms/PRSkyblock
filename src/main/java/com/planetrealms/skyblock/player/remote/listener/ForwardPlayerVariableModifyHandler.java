package com.planetrealms.skyblock.player.remote.listener;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.server.remote.ForwardRequestExecution;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.remote.event.ForwardPlayerVariableModifyEvent;
import com.planetrealms.skyblock.player.variable.PlayerVariablesConfig;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(ForwardPlayerVariableModifyEvent.class)
public class ForwardPlayerVariableModifyHandler implements RequestHandler<ForwardPlayerVariableModifyEvent, Boolean> {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public @NotNull CompletableFuture<Boolean> handle(@NotNull ForwardPlayerVariableModifyEvent event) {
        return ForwardRequestExecution.onMainThread(() -> this.execute(event));
    }

    private boolean execute(@NotNull ForwardPlayerVariableModifyEvent event) {
        if (!PlayerVariablesConfig.isDefined(event.getKey()))
            return false;

        // The data must be owned by this server, not loaded as a second MongoDB copy.
        final UUID playerId = event.getPlayerId();
        final PRPlayer player = this.playerManager.getFromCache(playerId);
        if (player == null || player.getOnlinePlayer() == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_DATA,
                    String.format("Player with ID %s not online or found in cache for variable modify event: %s", playerId, event)
            );
            return false;
        }

        try {
            if (event.getValue() == null)
                player.removePlayerVariable(event.getKey());
            else
                player.setPlayerVariable(event.getKey(), event.getValue());

            return true;
        } catch (Exception ex) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_DATA,
                    "Failed to process variable modify event for player: " + playerId,
                    ex
            );
            return false;
        }
    }
}
