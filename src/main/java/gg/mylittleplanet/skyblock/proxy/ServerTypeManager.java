package gg.mylittleplanet.skyblock.proxy;

import gg.mylittleplanet.commons.data.DataMapManager;
import gg.mylittleplanet.skyblock.proxy.proxy_bound.event.player.ProxyPlayerRedirectEvent;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class ServerTypeManager extends DataMapManager<UUID, CompletableFuture<String>> {

    /**
     * Request a server for the player to be redirected to.
     * @param playerId Player ID
     * @param serverType Server type
     * @return A CompletableFuture holding the server name they should be transferred to.
     */
    public @NotNull CompletableFuture<@Nullable String> requestServer(@NotNull UUID playerId, @NotNull RemoteServerType serverType) {
        final ProxyPlayerRedirectEvent event = new ProxyPlayerRedirectEvent(playerId, serverType, false);
        INSTANCE.getProxyEventBus().post(event);

        final CompletableFuture<String> future = new CompletableFuture<>();
        this.add(playerId, future);
        return future;
    }

    /**
     * Used for completing the future, when the server string is received.
     * @param server Server response
     * @implNote Internal use only!
     */
    public void onResponse(@NotNull UUID playerId, @Nullable String server) {
        final CompletableFuture<String> future = this.getAndRemove(playerId);
        if (future == null) return;

        future.complete(server);
    }
}
