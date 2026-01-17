package gg.mylittleplanet.skyblock.planet.remote.listener.player.member;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerLeaveEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.PlanetLeaveCmdExecutor.handlePlayerLeavePlanet;

@MLPRemoteListener(RemotePlanetPlayerLeaveEvent.class)
public class RemotePlanetPlayerLeaveListener implements PlanetEventSubscriber<RemotePlanetPlayerLeaveEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerLeaveEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();

        // if the planet is handled here, we can remove the player from the planet data here
        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        handlePlayerLeavePlanet(planetData, playerId);
    }
}