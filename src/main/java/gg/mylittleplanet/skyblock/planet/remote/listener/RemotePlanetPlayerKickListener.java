package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerKickEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand.*;

@MLPRemoteListener(eventType = RemotePlanetPlayerKickEvent.class)
public class RemotePlanetPlayerKickListener implements EventSubscriber<RemotePlanetPlayerKickEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerKickEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();
        final UUID targetId = event.getKickedPlayerId();
        final String planetOwnerName = playerManager.getPlayerNameById(planetId);

        if (playerManager.has(targetId)) {
            final MLPPlayer targetPlayer = playerManager.get(targetId);
            removePlanetFromPlayerData(
                    targetPlayer,
                    planetId
            );
        }

        if (!event.getRemoteServer().equals(INSTANCE.getServerId())) {
            final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(event.getInstanceId(), planetId);
            handleNotifiesAboutPlayerKick(
                    planetId,
                    playerId,
                    targetId,
                    planetOwnerName,
                    planetData.getMembers(true)
            );
            return;
        }

        final PlanetInstance planetInstance = planetManager.get(planetId);
        if (planetInstance != null) {
            final PlanetData planetData = planetInstance.getPlanetData();
            removePlayerFromPlanetData(
                    targetId,
                    planetData
            );

            handleNotifiesAboutPlayerKick(
                    planetId,
                    playerId,
                    targetId,
                    planetOwnerName,
                    planetData.getMembers(true)
            );
        }
    }
}