package gg.mylittleplanet.skyblock.planet.remote.listener.player.member;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerLeaveEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.PlanetLeaveCmdExecutor.handlePlayerLeavePlanet;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.PlanetLeaveCmdExecutor.notifyMembersAboutPlanetLeave;

// FIXME this! only go to target server
@MLPRemoteListener(RemotePlanetPlayerLeaveEvent.class)
public class RemotePlanetPlayerLeaveListener implements PlanetEventSubscriber<RemotePlanetPlayerLeaveEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerLeaveEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();
        final String targetServer = event.getRemoteServer();

        // if the event is not meant for this server, we just notify the members of the remote planet
        if (!targetServer.equals(INSTANCE.getServerId())) {
            final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
            final String planetOwnerName = playerManager.getPlayerNameByIdSafe(planetId);

            notifyMembersAboutPlanetLeave(
                    remotePlanetData.getMembersUUIDs(true),
                    playerId,
                    planetOwnerName,
                    false
            );
            return;
        }

        // if the planet is handled here, we can remove the player from the planet data here
        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        handlePlayerLeavePlanet(planetData, playerId);
    }
}