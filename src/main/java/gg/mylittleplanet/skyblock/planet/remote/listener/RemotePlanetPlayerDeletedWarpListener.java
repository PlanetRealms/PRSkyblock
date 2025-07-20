package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerDeletedWarpEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand.handleWarpDelete;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand.notifyMembersAboutWarpDeleted;

@MLPListener
@MLPRemoteListener(eventType = RemotePlanetPlayerDeletedWarpEvent.class)
public class RemotePlanetPlayerDeletedWarpListener implements Listener, EventSubscriber<RemotePlanetPlayerDeletedWarpEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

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