package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerInviteAcceptEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand.handleInviteAccept;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand.notifyMembersAboutInviteAccept;

@MLPRemoteListener(eventType = RemotePlanetPlayerInviteAcceptEvent.class)
public class RemotePlanetPlayerInviteAcceptListener implements EventSubscriber<RemotePlanetPlayerInviteAcceptEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerInviteAcceptEvent event) {
        final PlanetInvite invite = event.getInvite();
        final UUID planetId = event.getPlanetId();

        // if this server doesn't have the planet loaded, just notify the members of the planet on this server
        if (!event.getRemoteServer().equals(INSTANCE.getServerId())) {
            final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(event.getInstanceId(), planetId);
            final String planetOwnerName = playerManager.getPlayerNameById(planetId);

            notifyMembersAboutInviteAccept(
                    remotePlanetData.getMembers(true),
                    invite.getSenderId(),
                    planetOwnerName,
                    false
            );
            return;
        }

        // if the planet is loaded on this server, handle the invite accept here
        System.out.println("SERVER = " + INSTANCE.getServerId() + ", PLANET ID = " + planetId);
        System.out.println("MAP OF PLANETS = " + INSTANCE.getPlanetDataManager().getMap());
        final PlanetInstance instance = planetManager.get(planetId);
        handleInviteAccept(instance.getPlanetData(), invite);
    }
}