package gg.mylittleplanet.skyblock.planet.remote;

import gg.mylittleplanet.commons.data.DataMapManager;
import gg.mylittleplanet.skyblock.planet.remote.event.ForwardPlanetLoadEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class ForwardPlanetManager extends DataMapManager<UUID, CompletableFuture<RemotePlanetData>> {

    /**
     * Forward planet load to another server.
     * @param initiator Initiator UUID - can be null, used for adding the player to online members.
     * @param server Target server
     * @param planetId Planet ID to load
     * @return CompletableFuture with the RemotePlanetData, which can be null if the planet couldn't be loaded for some reason.
     */
    public @NotNull CompletableFuture<@Nullable RemotePlanetData> forwardPlanetLoad(@Nullable UUID initiator, @NotNull String server, @NotNull UUID planetId) {
        final ForwardPlanetLoadEvent event = new ForwardPlanetLoadEvent(planetId, initiator);
        INSTANCE.getRemoteEventBus().postToServer(event, server);

        final CompletableFuture<RemotePlanetData> future = new CompletableFuture<>();
        this.add(planetId, future);
        return future;
    }

    /**
     * Used for completing the future, when the RemotePlanetData is received.
     * @param data Remote planet data
     * @implNote Internal use only!
     */
    public void onRemotePlanetLoad(@NotNull UUID planetId, @Nullable RemotePlanetData data) {
        final CompletableFuture<RemotePlanetData> future = this.getAndRemove(planetId);
        if (future == null) return;

        future.complete(data);
    }
}
