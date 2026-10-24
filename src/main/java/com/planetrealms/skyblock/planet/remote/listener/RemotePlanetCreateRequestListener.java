package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetCreateRequestEvent;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetLoadEvent;
import com.planetrealms.toolkit.message_queue.RemoteRPCEventSubscriber;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

// FIXME this is just weird. We are returning an event as response + we are forwarding the whole planet data + we are returning null on some places too!
@PRRemoteListener(RemotePlanetCreateRequestEvent.class)
public class RemotePlanetCreateRequestListener implements RemoteRPCEventSubscriber<RemotePlanetCreateRequestEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull RemotePlanetCreateRequestEvent event) {
        // will create the world and the planet instance
        final PlanetData newPlanetData = new PlanetData(event.getPlayerId(), event.getTemplate());
        return this.planetManager.createNewPlanetInstanceAsync(newPlanetData)
                .<RPCResponse<?>>thenCompose(planet -> {
                    // something unexpected happened probably when creating the world
                    if (planet == null) {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLANET_INSTANCE,
                                "Error while creating new planet instance"
                        );
                        return CompletableFuture.completedFuture(
                                RPCResponse.forEvent(
                                        event,
                                        null
                                )
                        );
                    }
                    planet.addOnlineMember(event.getPlayerId());

                    return CompletableFuture.completedFuture(
                            RPCResponse.forEvent(
                                    event,
                                    new RemotePlanetLoadEvent(RemotePlanetData.of(planet))
                            )
                    );
                }).exceptionally(throwable -> {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_INSTANCE,
                            "Error while creating new planet instance",
                            throwable
                    );
                    return null;
                });
    }
}
