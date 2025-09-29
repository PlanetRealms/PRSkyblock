package gg.mylittleplanet.skyblock.planet.remote.listener.player.member;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerKickEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.removePlanetFromPlayerData;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.removePlayerFromPlanetData;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.PlanetKickCmdExecutor.handlePlayerKick;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.PlanetKickCmdExecutor.notifyEveryoneAboutPlayerKick;

@MLPRemoteListener(RemotePlanetPlayerKickEvent.class)
public class RemotePlanetPlayerKickListener implements EventSubscriber<RemotePlanetPlayerKickEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerKickEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();
        final UUID targetId = event.getKickedPlayerId();

        // if the player data is handled here, we can remove the planet from the player data here
        if (playerManager.has(targetId)) {
            final MLPPlayer targetPlayer = playerManager.getFromCache(targetId);
            removePlanetFromPlayerData(
                    targetPlayer,
                    planetId
            );
        }

        // if the event it is not meant for this server, we just notify the members of the remote planet
        if (!event.getRemoteServer().equals(INSTANCE.getServerId())) {
            final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(event.getInstanceId(), planetId);
            final String targetName = playerManager.getPlayerNameByIdSafe(targetId);
            notifyEveryoneAboutPlayerKick(
                    planetId,
                    playerId,
                    targetId,
                    targetName,
                    planetData.getMembersUUIDs(true),
                    false
            );
            return;
        }

        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        // if the planet instance is handled here, we can remove the player from the planet data here
        if (planetData != null) {
            removePlayerFromPlanetData(
                    targetId,
                    planetData
            );
            handlePlayerKick(
                    planetId,
                    targetId,
                    playerId,
                    planetData.getMembersUUIDs(true)
            );
        }
    }
}