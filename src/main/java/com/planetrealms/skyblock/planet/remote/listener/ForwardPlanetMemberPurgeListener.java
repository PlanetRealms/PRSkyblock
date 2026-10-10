package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.PlanetEventRPCSubscriber;
import com.planetrealms.skyblock.planet.remote.event.ForwardPlanetMemberPurgeEvent;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(ForwardPlanetMemberPurgeEvent.class)
public class ForwardPlanetMemberPurgeListener implements PlanetEventRPCSubscriber<ForwardPlanetMemberPurgeEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull ForwardPlanetMemberPurgeEvent event) {
        return CompletableFuture.supplyAsync(() ->
                this.planetDataManager.removePurgedMember(event.getPlanetId(), event.getPlayerId())
        ).<RPCResponse<?>>thenApply(success -> RPCResponse.forEvent(event, success))
                .exceptionally(ex -> RPCResponse.forEvent(event, false));
    }
}
