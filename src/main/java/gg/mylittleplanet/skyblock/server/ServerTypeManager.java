package gg.mylittleplanet.skyblock.server;

import gg.mylittleplanet.commons.data.DataMapManager;
import gg.mylittleplanet.protocol.event.player.connection.UpstreamPlayerRedirectRequestEvent;
import gg.mylittleplanet.protocol.server.ProtocolServerType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME update to RPCs
public class ServerTypeManager extends DataMapManager<UUID, CompletableFuture<String>> {

    public @NotNull CompletableFuture<@Nullable String> requestServer(@NotNull UUID playerId, @NotNull ProtocolServerType serverType) {
        final UpstreamPlayerRedirectRequestEvent event = new UpstreamPlayerRedirectRequestEvent(playerId, serverType, false);
        INSTANCE.getProxyEventBus().post(event);

        final CompletableFuture<String> future = new CompletableFuture<>();
        this.add(playerId, future);
        return future;
    }

    public void onResponse(@NotNull UUID playerId, @Nullable String server) {
        final CompletableFuture<String> future = this.getAndRemove(playerId);
        if (future == null) return;

        future.complete(server);
    }
}
