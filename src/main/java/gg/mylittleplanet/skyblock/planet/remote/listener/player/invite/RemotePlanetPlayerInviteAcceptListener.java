package gg.mylittleplanet.skyblock.planet.remote.listener.player.invite;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.invite.RemotePlanetPlayerInviteAcceptEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.PlanetJoinCmdExecutor.handleInviteAccept;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.PlanetJoinCmdExecutor.notifyMembersAboutInviteAccept;

@MLPRemoteListener(RemotePlanetPlayerInviteAcceptEvent.class)
public class RemotePlanetPlayerInviteAcceptListener implements PlanetEventSubscriber<RemotePlanetPlayerInviteAcceptEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerInviteAcceptEvent event) {
        final PlanetInvite invite = event.getInvite();
        final UUID planetId = event.getPlanetId();

        // if this server doesn't have the planet loaded, just notify the members of the planet on this server
        if (!event.getRemoteServer().equals(INSTANCE.getServerId())) {
            // FIXME shouldn't these things be using event.getRemoteServer() instead of event.getInstanceId()?
            //      AND I SEE THIS ISSUE ON A LOT OF LISTENERS. NOT 100% sure if I AM RIGHT ON THIS THOUGH?
            final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(event.getOriginServerId(), planetId);
            final String planetOwnerName = playerManager.getPlayerNameByIdSafe(planetId);

            notifyMembersAboutInviteAccept(
                    remotePlanetData.getMembersUUIDs(true),
                    invite.getSenderId(),
                    planetOwnerName,
                    false
            );
            return;
        }

        // if the planet is loaded on this server, handle the invite accept here
        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        handleInviteAccept(planetData, invite);
    }
}