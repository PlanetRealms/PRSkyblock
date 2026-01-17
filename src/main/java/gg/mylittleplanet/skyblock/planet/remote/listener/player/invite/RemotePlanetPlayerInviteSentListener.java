package gg.mylittleplanet.skyblock.planet.remote.listener.player.invite;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.invite.RemotePlanetPlayerInviteSentEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.PlanetInviteCmdExecutor.handleInviteSend;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.PlanetInviteCmdExecutor.notifyEveryoneAboutInviteSent;

// FIXME this! only go to target server
@MLPRemoteListener(RemotePlanetPlayerInviteSentEvent.class)
public class RemotePlanetPlayerInviteSentListener implements PlanetEventSubscriber<RemotePlanetPlayerInviteSentEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerInviteSentEvent event) {
        final PlanetInvite invite = event.getInvite();
        final UUID planetId = event.getPlanetId();
        final String targetServer = event.getRemoteServer();

        // if the server is not loaded here, just notify the members of the planet on this server
        if (!targetServer.equals(INSTANCE.getServerId())) {
            final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
            final Set<UUID> members = remotePlanetData.getMembersUUIDs(true);

            notifyEveryoneAboutInviteSent(
                    invite,
                    members,
                    false
            );

            return;
        }

        // if the planet is loaded on this server, handle the invite send here
        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        handleInviteSend(
                planetData,
                invite
        );
    }
}