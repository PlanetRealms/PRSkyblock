package gg.mylittleplanet.skyblock.planet.remote.listener.player.visitor;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.visitor.RemotePlanetVisitorBanEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.visitor.PlanetVisitorBanCmdExecutor.notifyMembersAboutVisitorBan;
import static gg.mylittleplanet.skyblock.planet.cmd.sub.visitor.PlanetVisitorBanCmdExecutor.notifySenderAndMembersAboutVisitorBan;

// FIXME this!
// FIXME does not work completely + not even sure if kick works 100% although seems to?
//      also need to add the actual logic to not allow the warp for banned visitors. And /tpa, /back etc..
// FIXME should also be posted to the server in need only and other stuff should be handled by remote sound and message send
@MLPRemoteListener(RemotePlanetVisitorBanEvent.class)
public class RemotePlanetVisitorBanListener implements PlanetEventSubscriber<RemotePlanetVisitorBanEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetVisitorBanEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();
        final UUID visitorId = event.getBannedVisitorId();
        final String targetServer = event.getRemoteServer();
        final String targetName = playerManager.getPlayerNameByIdSafe(visitorId);

        // if the player is here and the planet is also here, we can kick the player from the world
        if (INSTANCE.getServerId().equals(targetServer)) {
            final PlanetInstance planetInstance = planetManager.get(planetId);
            if (planetInstance == null) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.PLANET_VISITORS,
                        "Could not ban visitor %s from planet %s because the planet instance is null on server %s".formatted(
                                visitorId,
                                planetId,
                                targetServer
                        )
                );
                return;
            }
            // FIXME need to notify the visitor even remotely
            planetInstance.banVisitor(visitorId);
            notifyMembersAboutVisitorBan(
                    planetInstance.getPlanetData().getMembersUUIDs(true),
                    playerId,
                    targetName
            );
            return;
        }

        final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
        notifySenderAndMembersAboutVisitorBan(
                planetId,
                playerId,
                visitorId,
                targetName,
                planetData.getMembersUUIDs(true)
        );
    }
}