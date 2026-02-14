package gg.mylittleplanet.skyblock.planet.remote.listener.player.invite;

import gg.mylittleplanet.event.impl.rabbitmq.rpc.RPCResponse;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventRPCSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.event.player.invite.RemotePlanetPlayerInviteAcceptEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.PlanetJoinCmdExecutor.handleInviteAccept;

@MLPRemoteListener(RemotePlanetPlayerInviteAcceptEvent.class)
public class RemotePlanetPlayerInviteAcceptListener implements PlanetEventRPCSubscriber<RemotePlanetPlayerInviteAcceptEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull RemotePlanetPlayerInviteAcceptEvent event) {
        final PlanetInvite invite = event.getInvite();
        final UUID planetId = event.getPlanetId();

        // if the planet is loaded on this server, handle the invite accept here
        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        handleInviteAccept(planetData, invite);
        return CompletableFuture.completedFuture(RPCResponse.forEvent(event, true));
    }
}