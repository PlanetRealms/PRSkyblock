package gg.mylittleplanet.skyblock.planet.remote.listener.player.tag;

import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.event.tag.RemotePlanetSetPlanetTagEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlanetSetPlanetTagEvent.class)
public class RemotePlanetPlayerSetPlanetTagListener implements PlanetEventSubscriber<RemotePlanetSetPlanetTagEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetSetPlanetTagEvent event) {
        final UUID planetId = event.getPlanetId();
        final String tag = event.getTag();

        if (!event.getTargetServer().equals(INSTANCE.getServerId())) {
            planetDataManager.setCachedPlanetTag(planetId, tag);
            return;
        }

        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        planetDataManager.setPlanetTag(planetData, tag);
    }
}