package gg.mylittleplanet.skyblock.planet.remote.listener.player.tag;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.tag.RemotePlanetPlayerStealPlanetTagEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.tag.PlanetTagCmdExecutor.notifyMembersAboutTagSteal;

// FIXME this! only go to target server
@MLPRemoteListener(RemotePlanetPlayerStealPlanetTagEvent.class)
public class RemotePlanetPlayerStealPlanetTagListener implements PlanetEventSubscriber<RemotePlanetPlayerStealPlanetTagEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerStealPlanetTagEvent event) {
        final UUID planetId = event.getPlanetId();
        final UUID otherPlanetId = event.getOtherPlanetId();
        final String targetServer = event.getRemoteServer();

        if (!targetServer.equals(INSTANCE.getServerId())) {
            final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
            notifyMembersAboutTagSteal(
                    planetId,
                    planetData.getMembersUUIDs(true),
                    otherPlanetId
            );
            return;
        }

        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        planetData.setPlanetTag(null);
        notifyMembersAboutTagSteal(
                planetId,
                planetData.getMembersUUIDs(true),
                otherPlanetId
        );
    }
}