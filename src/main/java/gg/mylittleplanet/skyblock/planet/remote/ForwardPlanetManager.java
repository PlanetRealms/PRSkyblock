package gg.mylittleplanet.skyblock.planet.remote;

import gg.mylittleplanet.commons.map.ExpiringMap;
import gg.mylittleplanet.skyblock.planet.remote.event.ForwardPlanetLoadEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * This class holds data for forwarding planet loading.
 *
 * <p>When a request for forwarding planet loading is made, an event
 * is sent to the target server, and waits for a response event.</p>
 */
public class ForwardPlanetManager {
    private final ExpiringMap<UUID, CompletableFuture<RemotePlanetData>> map = new ExpiringMap<>(10000);

    public @NotNull CompletableFuture<@Nullable RemotePlanetData> forwardPlanetLoad(@Nullable UUID initiator, @NotNull String server, @NotNull UUID planetId) {
        final ForwardPlanetLoadEvent event = new ForwardPlanetLoadEvent(planetId, initiator);
        INSTANCE.getRemoteEventBus().postToServer(event, server);

        final CompletableFuture<RemotePlanetData> future = new CompletableFuture<>();
        this.map.add(planetId, future);
        return future;
    }

    public void onRemotePlanetLoad(@NotNull UUID planetId, @Nullable RemotePlanetData data) {
        final CompletableFuture<RemotePlanetData> future = this.map.remove(planetId);
        if (future == null) return;

        future.complete(data);
    }
}
