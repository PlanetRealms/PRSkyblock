package gg.mylittleplanet.skyblock.planet.remote;

import gg.mylittleplanet.commons.data.DataMapManager;
import gg.mylittleplanet.skyblock.planet.remote.event.ForwardPlanetLoadEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class ForwardPlanetManager extends DataMapManager<UUID, CompletableFuture<RemotePlanetData>> {

    public @NotNull CompletableFuture<@Nullable RemotePlanetData> forwardPlanetLoad(@Nullable UUID initiator, @NotNull String server, @NotNull UUID planetId) {
        final ForwardPlanetLoadEvent event = new ForwardPlanetLoadEvent(planetId, initiator);
        INSTANCE.getRemoteEventBus().postToServer(event, server);

        final CompletableFuture<RemotePlanetData> future = new CompletableFuture<>();
        this.add(planetId, future);
        return future;
    }

    public void onRemotePlanetLoad(@NotNull UUID planetId, @Nullable RemotePlanetData data) {
        final CompletableFuture<RemotePlanetData> future = this.getAndRemove(planetId);
        if (future == null) return;

        future.complete(data);
    }
}
