package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.remote.PlanetEventRPCSubscriber;
import com.planetrealms.skyblock.planet.remote.event.ForwardPlanetPurgeEvent;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(ForwardPlanetPurgeEvent.class)
public class ForwardPlanetPurgeListener implements PlanetEventRPCSubscriber<ForwardPlanetPurgeEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull ForwardPlanetPurgeEvent event) {
        return this.planetManager.purgePlanetAsync(event.getPlanetId())
                .<RPCResponse<?>>thenApply(success -> RPCResponse.forEvent(event, success));
    }
}
