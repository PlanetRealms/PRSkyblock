package gg.mylittleplanet.skyblock.server.proxy;

import gg.mylittleplanet.commons.data.DataMapManager;
import gg.mylittleplanet.protocol.ServerType;
import gg.mylittleplanet.skyblock.server.proxy.proxy_bound.event.player.UpstreamPlayerRedirectRequestEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class ServerTypeManager extends DataMapManager<UUID, CompletableFuture<String>> {

    public @NotNull CompletableFuture<@Nullable String> requestServer(@NotNull UUID playerId, @NotNull ServerType serverType) {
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
