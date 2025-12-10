package gg.mylittleplanet.skyblock.planet.remote;

import gg.mylittleplanet.commons.data.DataMapManager;
import gg.mylittleplanet.skyblock.planet.remote.event.ForwardPlanetCreateEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class ForwardPlanetCreateManager extends DataMapManager<UUID, CompletableFuture<RemotePlanetData>> {

    /**
     * Forward a planet creation to another server.
     * @param server Target server
     * @param playerId Player ID
     * @param template Template to use
     * @return CompletableFuture with the RemotePlanetData.
     */
    public @NotNull CompletableFuture<@NotNull RemotePlanetData> forwardPlanetCreate(@NotNull String server, @NotNull UUID playerId, @NotNull String template) {
        final ForwardPlanetCreateEvent event = new ForwardPlanetCreateEvent(playerId, template);
        INSTANCE.getRemoteEventBus().postToServer(event, server);

        final CompletableFuture<RemotePlanetData> future = new CompletableFuture<>();
        this.add(playerId, future);
        return future;
    }

    /**
     * Used for completing the future, when the RemotePlanetData is received.
     * @param data Remote planet data
     * @implNote Internal use only!
     */
    public void onRemotePlanetCreate(@NotNull RemotePlanetData data) {
        final UUID planetId = data.getPlanetId();
        final CompletableFuture<RemotePlanetData> future = this.getAndRemove(planetId);
        if (future == null) return;

        future.complete(data);
    }
}
