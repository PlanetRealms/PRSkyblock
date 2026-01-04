package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.ForwardPlanetLoadEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.ForwardPlanetLoadResponseEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(ForwardPlanetLoadEvent.class)
public class ForwardPlanetLoadListener implements PlanetEventSubscriber<ForwardPlanetLoadEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEventInternal(@NotNull ForwardPlanetLoadEvent event) {
        final UUID planetId = event.getPlanetId();
        this.planetManager.resolveLocalPlanetInstanceAsync(null, planetId)
                .thenAccept(planetInstance -> {
                    final UUID initiator = event.getPlayerId();
                    if (planetInstance != null && initiator != null)
                        planetInstance.getOnlineMembers().add(initiator);

                    final RemotePlanetData remotePlanetData = planetInstance == null ?
                            null :
                            RemotePlanetData.of(planetInstance);

                    final ForwardPlanetLoadResponseEvent responseEvent = new ForwardPlanetLoadResponseEvent(planetId, remotePlanetData);
                    INSTANCE.getRemoteEventBus().postToServer(responseEvent, event.getOriginServerId());
                });
    }
}