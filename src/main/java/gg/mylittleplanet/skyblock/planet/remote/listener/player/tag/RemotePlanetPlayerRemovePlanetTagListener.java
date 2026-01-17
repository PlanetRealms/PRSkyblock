package gg.mylittleplanet.skyblock.planet.remote.listener.player.tag;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.event.player.tag.RemotePlanetPlayerRemovePlanetTagEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME this! only go to target server
@MLPRemoteListener(RemotePlanetPlayerRemovePlanetTagEvent.class)
public class RemotePlanetPlayerRemovePlanetTagListener implements PlanetEventSubscriber<RemotePlanetPlayerRemovePlanetTagEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerRemovePlanetTagEvent event) {
        final UUID planetId = event.getPlanetId();

        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        planetData.setPlanetTag(null);
    }
}