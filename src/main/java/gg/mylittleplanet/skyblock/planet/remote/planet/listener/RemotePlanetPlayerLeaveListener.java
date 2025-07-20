package gg.mylittleplanet.skyblock.planet.remote.planet.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.planet.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.planet.event.player.RemotePlanetPlayerLeaveEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand.handlePlayerLeavePlanet;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand.notifyMembersAboutPlanetLeave;

@MLPListener
@MLPRemoteListener(eventType = RemotePlanetPlayerLeaveEvent.class)
public class RemotePlanetPlayerLeaveListener implements Listener, EventSubscriber<RemotePlanetPlayerLeaveEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerLeaveEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetData().getPlanetId();

        if (!event.getInstanceId().equals(INSTANCE.getServerId())) {
            final RemotePlanetData remotePlanetData = event.getPlanetData();
            final String planetOwnerName = playerManager.getPlayerNameById(planetId);

            notifyMembersAboutPlanetLeave(
                    remotePlanetData.getMembers(true),
                    playerId,
                    planetOwnerName
            );
            return;
        }

        final PlanetData planetData = planetDataManager.get(planetId);
        handlePlayerLeavePlanet(planetData, playerId);
    }
}