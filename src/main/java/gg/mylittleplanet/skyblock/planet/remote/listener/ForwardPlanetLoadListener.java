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
        // FIXME try to see why the return null causes issues (Wega)
        return this.planetManager.resolveLocalPlanetInstanceAsync(null, event.getPlanetId())
                .<RPCResponse<?>>thenCompose(planet -> {
                    // something unexpected happened probably when creating the world
                    if (planet == null) {
                        ErrorLog.unexpectedError(
                                DebugSourceImpl.PLANET_COMMANDS,
                                "Error while loading planet instance"
                        );
                        return CompletableFuture.completedFuture(null);
                    }

                    return CompletableFuture.completedFuture(
                            RPCResponse.forEvent(
                                    event,
                                    new RemotePlanetLoadEvent(RemotePlanetData.of(planet))
                            )
                    );
                }).exceptionally(throwable -> {
                    ErrorLog.unexpectedError(
                            DebugSourceImpl.PLANET_COMMANDS,
                            "Error while loading planet instance",
                            throwable
                    );
                    return null;
                });
    }
}
