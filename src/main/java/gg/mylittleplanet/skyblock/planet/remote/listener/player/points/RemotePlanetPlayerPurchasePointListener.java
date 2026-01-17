package gg.mylittleplanet.skyblock.planet.remote.listener.player.points;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.points.RemotePlanetPlayerPurchasePointEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.points.PlanetPointsUtils.notifyMembersAboutBonusPointsPurchase;

// FIXME this! only go to target server
@MLPRemoteListener(RemotePlanetPlayerPurchasePointEvent.class)
public class RemotePlanetPlayerPurchasePointListener implements PlanetEventSubscriber<RemotePlanetPlayerPurchasePointEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerPurchasePointEvent event) {
        final UUID planetId = event.getPlanetId();
        final UUID playerId = event.getPlayerId();
        final int amount = event.getPointsPurchased();
        final String targetServer = event.getRemoteServer();

        // if the event it is not meant for this server, we just notify the members of the remote planet
        if (!targetServer.equals(INSTANCE.getServerId())) {
            final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
            notifyMembersAboutBonusPointsPurchase(
                    planetId,
                    planetData.getMembersUUIDs(true),
                    playerId,
                    amount,
                    planetData.getPlanetConfig().pointPurchases().maxPlanetPoints() - planetData.getPurchasedPointsToday()
            );

            return;
        }

        final PlanetData planetData = this.planetDataManager.getFromCache(planetId);
        planetData.purchasePoint(event.getPointsPurchased());

        notifyMembersAboutBonusPointsPurchase(
                planetId,
                planetData.getMembersUUIDs(true),
                playerId,
                amount,
                planetData.getPlanetConfig().pointPurchases().maxPlanetPoints() - planetData.getPurchasedPointsToday()
        );
    }
}