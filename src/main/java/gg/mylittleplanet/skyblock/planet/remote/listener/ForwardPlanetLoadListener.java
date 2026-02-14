package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.impl.rabbitmq.rpc.RPCResponse;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.ForwardPlanetLoadEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetLoadEvent;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.message_queue.RemoteRPCEventSubscriber;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(ForwardPlanetLoadEvent.class)
public class ForwardPlanetLoadListener implements RemoteRPCEventSubscriber<ForwardPlanetLoadEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull ForwardPlanetLoadEvent event) {
        System.out.println("RECEIVED PLANET LOAD REQUEST FOR PLANET " + event.getPlanetId() + " FROM " + event.getOriginServerId());
        return this.planetManager.resolveLocalPlanetInstanceAsync(null, event.getPlanetId())
                .<RPCResponse<?>>thenCompose(planet -> {
                    System.out.println("PLANET LOAD RESULT: " + (planet == null ? "null" : "found"));
                    // something unexpected happened probably when creating the world
                    if (planet == null) {
                        return CompletableFuture.completedFuture(
                                RPCResponse.forEvent(
                                        event,
                                        null
                                )
                        );
                    }

                    return CompletableFuture.completedFuture(
                            RPCResponse.forEvent(
                                    event,
                                    RemotePlanetData.of(planet)
                            )
                    );
                }).exceptionally(throwable -> {
                    System.out.println("ERROR WHILE LOADING PLANET " + event.getPlanetId() + ": " + throwable.getMessage());
                    ErrorLog.unexpectedError(
                            DebugSourceImpl.PLANET_COMMANDS,
                            "Error while loading forwarded planet instance",
                            throwable
                    );
                    return null;
                });
    }
}
