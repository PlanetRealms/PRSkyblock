package gg.mylittleplanet.skyblock.planet.remote.listener.player.visitor;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.event.player.visitor.RemotePlanetVisitorKickEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlanetVisitorKickEvent.class)
public class RemotePlanetVisitorKickListener implements PlanetEventSubscriber<RemotePlanetVisitorKickEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetVisitorKickEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();
        final UUID visitorId = event.getKickedVisitorId();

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
    }
}