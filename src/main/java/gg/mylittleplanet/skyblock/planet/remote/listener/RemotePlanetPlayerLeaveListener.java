package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerLeaveEvent;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
@MLPRemoteListener(eventType = RemotePlanetPlayerLeaveEvent.class)
public class RemotePlanetPlayerLeaveListener implements Listener, EventSubscriber<RemotePlanetPlayerLeaveEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerLeaveEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetData().getPlanetId();

        if (!event.getInstanceId().equals(INSTANCE.getServerId())) {
            final RemotePlanetData remotePlanetData = event.getPlanetData();
            final String planetOwnerName = planetManager.getPlanetOwnerName(planetId);

            PlanetCommand.notifyMembersAboutPlanetLeave(
                    remotePlanetData.getMembers(true),
                    playerId,
                    planetOwnerName
            );
            return;
        }

        final PlanetData planetData = planetDataManager.get(planetId);
        PlanetCommand.handlePlayerLeavePlanet(planetData, playerId);
    }
}