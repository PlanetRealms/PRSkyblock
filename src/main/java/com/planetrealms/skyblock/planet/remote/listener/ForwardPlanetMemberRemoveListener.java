package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.PlanetEventRPCSubscriber;
import com.planetrealms.skyblock.planet.remote.event.ForwardPlanetMemberRemoveEvent;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(ForwardPlanetMemberRemoveEvent.class)
public class ForwardPlanetMemberRemoveListener implements PlanetEventRPCSubscriber<ForwardPlanetMemberRemoveEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull ForwardPlanetMemberRemoveEvent event) {
        final boolean result = this.planetDataManager.removeMember(event.getPlanetId(), event.getPlayerId());
        return CompletableFuture.completedFuture(RPCResponse.forEvent(event, result));
    }
}
