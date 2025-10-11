package gg.mylittleplanet.skyblock.planet.remote;

import gg.mylittleplanet.commons.data.DataMapManager;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetExternalLoadEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class ForwardRemotePlanetManager extends DataMapManager<UUID, CompletableFuture<RemotePlanetData>> {

    public @NotNull CompletableFuture<RemotePlanetData> forwardPlanetLoad(@NotNull String server, @NotNull UUID planetId) {
        final RemotePlanetExternalLoadEvent event = new RemotePlanetExternalLoadEvent(planetId);
        INSTANCE.getRemoteEventBus().postToServer(event, server);

        final CompletableFuture<RemotePlanetData> future = new CompletableFuture<>();
        this.add(planetId, future);
        return future;
    }

    public void onRemotePlanetLoad(@NotNull RemotePlanetData data) {
        final UUID planetId = data.getPlanetId();
        final CompletableFuture<RemotePlanetData> future = this.getAndRemove(planetId);
        if (future == null) return;

        future.complete(data);
    }
}
