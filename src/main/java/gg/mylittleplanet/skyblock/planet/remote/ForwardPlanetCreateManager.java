package gg.mylittleplanet.skyblock.planet.remote;

import gg.mylittleplanet.commons.map.ExpiringMap;
import gg.mylittleplanet.skyblock.planet.remote.event.ForwardPlanetCreateEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * This class holds data for forwarding planet creations.
 *
 * <p>When a request for forwarding planet creation is made, an event
 * is sent to the target server, and waits for a response event.</p>
 */
public class ForwardPlanetCreateManager {
    private final ExpiringMap<UUID, CompletableFuture<RemotePlanetData>> map = new ExpiringMap<>(15000); // planet creation might take a bit longer, so higher TTL

    public @NotNull CompletableFuture<@NotNull RemotePlanetData> forwardPlanetCreate(@NotNull String server, @NotNull UUID playerId, @NotNull String template) {
        final ForwardPlanetCreateEvent event = new ForwardPlanetCreateEvent(playerId, template);
        INSTANCE.getRemoteEventBus().postToServer(event, server);

        final CompletableFuture<RemotePlanetData> future = new CompletableFuture<>();
        this.map.add(playerId, future);
        return future;
    }

    public void onRemotePlanetCreate(@NotNull RemotePlanetData data) {
        final UUID planetId = data.getPlanetId();
        final CompletableFuture<RemotePlanetData> future = this.map.remove(planetId);
        if (future == null) return;

        future.complete(data);
    }
}
