package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.remote.PlanetEventRPCSubscriber;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetPurgeRequestEvent;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlanetPurgeRequestEvent.class)
public class RemotePlanetPurgeRequestListener implements PlanetEventRPCSubscriber<RemotePlanetPurgeRequestEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull RemotePlanetPurgeRequestEvent event) {
        return this.planetManager.purgePlanetAsync(event.getPlanetId())
                .thenApply(success -> RPCResponse.forEvent(event, success));
    }
}
