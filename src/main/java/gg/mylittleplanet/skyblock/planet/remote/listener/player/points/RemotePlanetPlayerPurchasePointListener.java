package gg.mylittleplanet.skyblock.planet.remote.listener.player.points;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.points.gui.PlanetPointsGUI;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.event.player.points.RemotePlanetPlayerPurchasePointEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlanetPlayerPurchasePointEvent.class)
public class RemotePlanetPlayerPurchasePointListener implements PlanetEventSubscriber<RemotePlanetPlayerPurchasePointEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerPurchasePointEvent event) {
        final UUID planetId = event.getPlanetId();

        final PlanetData planetData = this.planetDataManager.getFromCache(planetId);
        PlanetPointsGUI.handlePurchasePoints(planetData, event.getPlayerId(), event.getPointsPurchased());
    }
}