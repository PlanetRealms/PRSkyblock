package gg.mylittleplanet.skyblock.planet.remote.planet.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.remote.planet.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.planet.event.player.RemotePlanetPlayerDeletedWarpEvent;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand.handleWarpDelete;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand.notifyMembersAboutWarpDeleted;

@MLPListener
@MLPRemoteListener(eventType = RemotePlanetPlayerDeletedWarpEvent.class)
public class RemotePlanetPlayerDeletedWarpListener implements Listener, EventSubscriber<RemotePlanetPlayerDeletedWarpEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerDeletedWarpEvent event) {
        final UUID playerId = event.getPlayerId();
        final RemotePlanetData remotePlanetData = event.getPlanetData();
        final UUID planetId = remotePlanetData.getPlanetId();

        if (!event.getInstanceId().equals(INSTANCE.getServerId())) {
            // If this server doesn't have the planet loaded, just notify the members of the planet on this server
            notifyMembersAboutWarpDeleted(
                    remotePlanetData.getMembers(true),
                    playerId
            );
            return;
        }

        planetManager.resolveLocalPlanetInstanceAsync(planetId).thenAccept(planet -> {
            final PlanetData planetData = planet.getPlanetData();
            handleWarpDelete(planetData, playerId);
        });
    }
}