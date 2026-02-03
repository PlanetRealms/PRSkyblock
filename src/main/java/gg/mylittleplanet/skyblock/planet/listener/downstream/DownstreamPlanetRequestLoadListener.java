package gg.mylittleplanet.skyblock.planet.listener.downstream;

import gg.mylittleplanet.protocol.event.ProtocolRequestEventSubscriber;
import gg.mylittleplanet.protocol.event.planet.DownstreamPlanetRequestLoadEvent;
import gg.mylittleplanet.protocol.event.planet.UpstreamPlanetLoadEvent;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(DownstreamPlanetRequestLoadEvent.class)
public class DownstreamPlanetRequestLoadListener implements ProtocolRequestEventSubscriber<DownstreamPlanetRequestLoadEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public @NotNull CompletableFuture<Void> onEventInternal(@NotNull DownstreamPlanetRequestLoadEvent event) {
        return this.planetManager.resolveLocalPlanetInstanceAsync(null, event.getPlanetId())
                .thenAccept(planetInstance -> {
                    final UUID loader = event.getLoader();
                    if (loader != null)
                        planetInstance.addOnlineMember(loader);

                    event.setResponse(new UpstreamPlanetLoadEvent(
                            planetInstance.getPlanetId(),
                            RemotePlanetData.of(planetInstance).toProtocolData())
                    );
                })
                .exceptionally(ex -> {
                    ex.printStackTrace();
                    return null;
                });
    }
}
