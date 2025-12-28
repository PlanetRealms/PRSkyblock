package gg.mylittleplanet.skyblock.planet.remote.listener.points;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.event.points.RemotePlanetPointsModifyEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlanetPointsModifyEvent.class)
public class RemotePlanetPointsModifyListener implements PlanetEventSubscriber<RemotePlanetPointsModifyEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPointsModifyEvent event) {
        final UUID planetId = event.getPlanetId();
        final PlanetData planetData = this.planetDataManager.getFromCache(planetId);
        if (planetData == null) return;

        planetData.addPoints(event.getSourceType(), event.getContext());
    }
}
