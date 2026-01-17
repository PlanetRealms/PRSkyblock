package gg.mylittleplanet.skyblock.planet.remote.listener.player.visitor;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.visitor.RemotePlanetVisitorKickEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.visitor.PlanetVisitorKickCmdExecutor.notifyMembersAboutVisitorKick;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.visitor.PlanetVisitorKickCmdExecutor.notifySenderAndMembersAboutVisitorKick;

// FIXME this! only go to target server
@MLPRemoteListener(RemotePlanetVisitorKickEvent.class)
public class RemotePlanetVisitorKickListener implements PlanetEventSubscriber<RemotePlanetVisitorKickEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetVisitorKickEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();
        final UUID visitorId = event.getKickedVisitorId();
        final String targetServer = event.getRemoteServer();
        final String targetName = playerManager.getPlayerNameByIdSafe(visitorId);

        // if the player is here and the planet is also here, we can kick the player from the world
        if (INSTANCE.getServerId().equals(targetServer)) {
            final Player visitorPlayer = Bukkit.getPlayer(visitorId);
            final PlanetInstance planetInstance = planetManager.get(planetId);
            if (visitorPlayer == null || planetInstance == null) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.PLANET_VISITORS,
                        "Kicking visitor from local planet but visitor or planet is null: visitorId=%s, planetId=%s, kickerId=%s".formatted(
                                visitorId,
                                planetId,
                                playerId
                        )
                );
                return;
            }
            planetInstance.kickVisitor(visitorPlayer);
            notifyMembersAboutVisitorKick(
                    planetInstance.getPlanetData().getMembersUUIDs(true),
                    playerId,
                    targetName
            );
            return;
        }

        final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
        notifySenderAndMembersAboutVisitorKick(
                planetId,
                playerId,
                visitorId,
                targetName,
                planetData.getMembersUUIDs(true)
        );
    }
}