package gg.mylittleplanet.skyblock.planet.listener.downstream;

import gg.mylittleplanet.event.impl.rabbitmq.rpc.RPCResponse;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.protocol.event.ProtocolRPCEventSubscriber;
import gg.mylittleplanet.protocol.event.planet.DownstreamPlanetRequestLoadEvent;
import gg.mylittleplanet.protocol.event.planet.UpstreamPlanetLoadEvent;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(DownstreamPlanetRequestLoadEvent.class)
public class DownstreamPlanetRequestLoadListener implements ProtocolRPCEventSubscriber<DownstreamPlanetRequestLoadEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull DownstreamPlanetRequestLoadEvent event) {
        return this.planetManager.resolveLocalPlanetInstanceAsync(null, event.getPlanetId())
                .<RPCResponse<?>>thenCompose(planetInstance -> {
                    final UUID loader = event.getLoader();
                    if (loader != null)
                        planetInstance.addOnlineMember(loader);

                    return CompletableFuture.completedFuture(
                            RPCResponse.forEvent(
                                    event,
                                    new UpstreamPlanetLoadEvent(
                                            planetInstance.getPlanetId(),
                                            RemotePlanetData.of(planetInstance).toProtocolData())
                            )
                    );
                })
                .exceptionally(ex -> {
                    ex.printStackTrace();
                    return RPCResponse.forEvent(event, null);
                });
    }
}
