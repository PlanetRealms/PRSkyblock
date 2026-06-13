package com.planetrealms.skyblock.planet.listener.downstream;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.event.ProtocolRPCEventSubscriber;
import com.planetrealms.protocol.event.planet.DownstreamPlanetRequestLoadEvent;
import com.planetrealms.protocol.event.planet.UpstreamPlanetLoadEvent;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(DownstreamPlanetRequestLoadEvent.class)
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
