package com.planetrealms.skyblock.planet.remote.listener.player.invite;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.invite.PlanetInvite;
import com.planetrealms.skyblock.planet.remote.PlanetEventRPCSubscriber;
import com.planetrealms.skyblock.planet.remote.event.player.invite.ForwardPlanetPlayerInviteSentEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.cmd.sub.PlanetInviteCmdExecutor.handleInviteSend;

@PRRemoteListener(ForwardPlanetPlayerInviteSentEvent.class)
public class ForwardPlanetPlayerInviteSentListener implements PlanetEventRPCSubscriber<ForwardPlanetPlayerInviteSentEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull ForwardPlanetPlayerInviteSentEvent event) {
        final PlanetInvite invite = event.getInvite();
        final UUID planetId = event.getPlanetId();

        // if the planet is loaded on this server, handle the invite send here
        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        if (planetData == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_INVITE,
                    "Could not handle remote invite sent for planet " + planetId + " because planet data is null in cache"
            );
            return CompletableFuture.completedFuture(RPCResponse.forEvent(event, false));
        }

        try {
            handleInviteSend(
                    planetData,
                    invite
            );
            return CompletableFuture.completedFuture(RPCResponse.forEvent(event, true));
        } catch (Exception ex) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_INVITE,
                    "Failed to handle remote invite sent for planet " + planetId,
                    ex
            );
            return CompletableFuture.completedFuture(RPCResponse.forEvent(event, false));
        }
    }
}