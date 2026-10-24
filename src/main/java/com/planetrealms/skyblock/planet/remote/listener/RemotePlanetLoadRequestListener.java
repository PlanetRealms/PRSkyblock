package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetLoadRequestEvent;
import com.planetrealms.toolkit.message_queue.RemoteRPCEventSubscriber;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlanetLoadRequestEvent.class)
public class RemotePlanetLoadRequestListener implements RemoteRPCEventSubscriber<RemotePlanetLoadRequestEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull RemotePlanetLoadRequestEvent event) {
        return this.planetManager.resolveLocalPlanetInstanceAsync(null, event.getPlanetId())
                .<RPCResponse<?>>thenCompose(planet ->
                        CompletableFuture.completedFuture(
                                RPCResponse.forEvent(
                                        event,
                                        // planet can be null if it was not created yet
                                        planet == null ? null : RemotePlanetData.of(planet)
                                )
                        )
                )
                .exceptionally(throwable -> {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_INSTANCE,
                            "Error while loading forwarded planet instance",
                            throwable
                    );
                    return null;
                });
    }
}
