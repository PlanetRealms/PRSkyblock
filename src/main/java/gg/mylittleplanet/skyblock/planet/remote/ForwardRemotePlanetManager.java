package gg.mylittleplanet.skyblock.planet.remote;

import gg.mylittleplanet.commons.data.DataMapManager;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetForwardLoadEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class ForwardRemotePlanetManager extends DataMapManager<UUID, CompletableFuture<RemotePlanetData>> {

    public @NotNull CompletableFuture<@Nullable RemotePlanetData> forwardPlanetLoad(@NotNull String server, @NotNull UUID planetId) {
        final RemotePlanetForwardLoadEvent event = new RemotePlanetForwardLoadEvent(planetId);
        INSTANCE.getRemoteEventBus().postToServer(event, server);

        final CompletableFuture<RemotePlanetData> future = new CompletableFuture<>();
        this.add(planetId, future);
        return future;
    }

    public void onRemotePlanetLoad(@NotNull UUID planetId, @Nullable RemotePlanetData data) {
        System.out.println("Remote planet loading: " + data + " UUID: " + planetId);
        final CompletableFuture<RemotePlanetData> future = this.getAndRemove(planetId);
        if (future == null) return;

        future.complete(data);
    }
}
