package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.impl.rabbitmq.rpc.RPCResponse;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.ForwardPlanetCreateEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetLoadEvent;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.message_queue.RemoteRPCEventSubscriber;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(ForwardPlanetCreateEvent.class)
public class ForwardPlanetCreateListener implements RemoteRPCEventSubscriber<ForwardPlanetCreateEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull ForwardPlanetCreateEvent event) {
        // will create the world and the planet instance
        final PlanetData newPlanetData = new PlanetData(event.getPlayerId(), event.getTemplate());
        return this.planetManager.createNewPlanetInstanceAsync(newPlanetData)
                .<RPCResponse<?>>thenCompose(planet -> {
                    // something unexpected happened probably when creating the world
                    if (planet == null) {
                        ErrorLog.unexpectedError(
                                DebugSourceImpl.PLANET_COMMANDS,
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
                    ErrorLog.unexpectedError(
                            DebugSourceImpl.PLANET_COMMANDS,
                            "Error while creating new planet instance",
                            throwable
                    );
                    return null;
                });
    }
}
