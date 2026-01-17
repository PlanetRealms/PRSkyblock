package gg.mylittleplanet.skyblock.planet.remote.listener.player.tag;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.tag.RemotePlanetPlayerRemovePlanetTagEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.tag.PlanetTagRemoveCmdExecutor.notifyMembersAboutTagRemove;

// FIXME this! only go to target server
@MLPRemoteListener(RemotePlanetPlayerRemovePlanetTagEvent.class)
public class RemotePlanetPlayerRemovePlanetTagListener implements PlanetEventSubscriber<RemotePlanetPlayerRemovePlanetTagEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerRemovePlanetTagEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();
        final String targetServer = event.getRemoteServer();

        if (!targetServer.equals(INSTANCE.getServerId())) {
            final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
            notifyMembersAboutTagRemove(
                    playerId,
                    planetId,
                    planetData.getMembersUUIDs(true)
            );
            return;
        }

        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        planetData.setPlanetTag(null);
        notifyMembersAboutTagRemove(
                playerId,
                planetId,
                planetData.getMembersUUIDs(true)
        );
    }
}