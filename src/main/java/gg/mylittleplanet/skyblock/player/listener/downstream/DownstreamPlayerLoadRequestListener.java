package gg.mylittleplanet.skyblock.player.listener.downstream;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.event.ProtocolRequestEventSubscriber;
import gg.mylittleplanet.protocol.event.player.connection.DownstreamPlayerLoadRequestEvent;
import gg.mylittleplanet.protocol.event.player.connection.UpstreamPlayerLoadedEvent;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.exception.PlayerLockedException;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(DownstreamPlayerLoadRequestEvent.class)
public class DownstreamPlayerLoadRequestListener implements ProtocolRequestEventSubscriber<DownstreamPlayerLoadRequestEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public @NotNull CompletableFuture<Void> onEventInternal(@NotNull DownstreamPlayerLoadRequestEvent event) {
        final UUID playerId = event.getPlayerId();
        try {
            this.playerManager.loadFromDatabase(playerId, event.isInitialJoin());
        } catch (PlayerLockedException e) {
            ErrorLog.unexpectedError(
                    DebugSourceImpl.PLAYER_CONNECTION,
                    "Player is already locked: " + playerId
            );
            event.setResponse(null);
            return CompletableFuture.completedFuture(null);
        }
        event.setResponse(new UpstreamPlayerLoadedEvent(playerId));
        return CompletableFuture.completedFuture(null);
    }
}
