package gg.mylittleplanet.skyblock.planet.remote;

import gg.mylittleplanet.commons.data.DataMapManager;
import gg.mylittleplanet.skyblock.planet.remote.event.PlanetForwardCreateEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class ForwardPlanetCreateManager extends DataMapManager<UUID, CompletableFuture<RemotePlanetData>> {

    public @NotNull CompletableFuture<@NotNull RemotePlanetData> forwardPlanetCreate(@NotNull String server, @NotNull UUID playerId, @NotNull String template) {
        final PlanetForwardCreateEvent event = new PlanetForwardCreateEvent(playerId, template);
        INSTANCE.getRemoteEventBus().postToServer(event, server);

        final CompletableFuture<RemotePlanetData> future = new CompletableFuture<>();
        this.add(playerId, future);
        return future;
    }

    public void onRemotePlanetCreate(@NotNull RemotePlanetData data) {
        final UUID planetId = data.getPlanetId();
        final CompletableFuture<RemotePlanetData> future = this.getAndRemove(planetId);
        if (future == null) return;

        future.complete(data);
    }
}
