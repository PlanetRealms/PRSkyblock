package gg.mylittleplanet.skyblock.planet.remote.listener.player.tag;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.tag.RemotePlanetPlayerSetPlanetTagEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.tag.PlanetTagCmdExecutor.notifyMembersAboutTagSet;

// FIXME this! only go to target server
@MLPRemoteListener(RemotePlanetPlayerSetPlanetTagEvent.class)
public class RemotePlanetPlayerSetPlanetTagListener implements PlanetEventSubscriber<RemotePlanetPlayerSetPlanetTagEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerSetPlanetTagEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();
        final String tag = event.getTag();
        final String targetServer = event.getRemoteServer();

        if (!targetServer.equals(INSTANCE.getServerId())) {
            final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
            notifyMembersAboutTagSet(
                    playerId,
                    planetId,
                    planetData.getMembersUUIDs(true),
                    tag
            );
            return;
        }

        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        planetData.setPlanetTag(tag);
        notifyMembersAboutTagSet(
                playerId,
                planetId,
                planetData.getMembersUUIDs(true),
                tag
        );
    }
}