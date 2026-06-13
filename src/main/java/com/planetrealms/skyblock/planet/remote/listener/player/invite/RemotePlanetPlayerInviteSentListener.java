package com.planetrealms.skyblock.planet.remote.listener.player.invite;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.invite.PlanetInvite;
import com.planetrealms.skyblock.planet.remote.PlanetEventRPCSubscriber;
import com.planetrealms.skyblock.planet.remote.event.player.invite.RemotePlanetPlayerInviteSentEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.cmd.sub.PlanetInviteCmdExecutor.handleInviteSend;

@PRRemoteListener(RemotePlanetPlayerInviteSentEvent.class)
public class RemotePlanetPlayerInviteSentListener implements PlanetEventRPCSubscriber<RemotePlanetPlayerInviteSentEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull RemotePlanetPlayerInviteSentEvent event) {
        final PlanetInvite invite = event.getInvite();
        final UUID planetId = event.getPlanetId();

        // if the planet is loaded on this server, handle the invite send here
        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        handleInviteSend(
                planetData,
                invite
        );
        return CompletableFuture.completedFuture(RPCResponse.forEvent(event, true));
    }
}