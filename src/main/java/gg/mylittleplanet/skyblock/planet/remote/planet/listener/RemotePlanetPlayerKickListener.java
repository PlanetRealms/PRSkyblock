package gg.mylittleplanet.skyblock.planet.remote.planet.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.planet.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.planet.event.player.RemotePlanetPlayerKickEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand.*;

@MLPListener
@MLPRemoteListener(eventType = RemotePlanetPlayerKickEvent.class)
public class RemotePlanetPlayerKickListener implements Listener, EventSubscriber<RemotePlanetPlayerKickEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerKickEvent event) {
        final UUID playerId = event.getPlayerId();
        final RemotePlanetData remotePlanetData = event.getPlanetData();
        final UUID planetId = remotePlanetData.getPlanetId();
        final UUID targetId = event.getKickedPlayerId();

        final PlanetData planetData = planetDataManager.get(planetId);

        final @Nullable Player targetPlayerBukkit = Bukkit.getPlayer(targetId);
        if (targetPlayerBukkit != null) {
            PlanetCommand.removePlayerFromPlayerData(
                    targetId,
                    planetData
            );
        }

        if (!event.getInstanceId().equals(INSTANCE.getServerId())) {
            final String planetOwnerName = playerManager.getPlayerNameById(planetId);

            notifyMembersAboutPlayerKick(
                    remotePlanetData.getMembers(true),
                    playerId,
                    planetOwnerName
            );
            notifyKickedPlayerAboutKick(
                    targetId,
                    planetData.getPlanetId()
            );
            return;
        }

        removePlayerFromPlanetData(
                targetId,
                planetData
        );

        notifyMembersAboutPlayerKick(
                planetData.getMembers(true),
                playerId,
                playerManager.getPlayerNameById(playerId)
        );

        notifyKickedPlayerAboutKick(
                targetId,
                planetData.getPlanetId()
        );
    }
}