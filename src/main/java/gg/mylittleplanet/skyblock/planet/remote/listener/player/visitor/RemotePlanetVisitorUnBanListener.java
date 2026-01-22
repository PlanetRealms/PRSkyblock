package gg.mylittleplanet.skyblock.planet.remote.listener.player.visitor;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.cmd.sub.visitor.PlanetVisitorUnBanCmdExecutor;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.event.player.visitor.RemotePlanetVisitorUnBanEvent;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlanetVisitorUnBanEvent.class)
public class RemotePlanetVisitorUnBanListener implements PlanetEventSubscriber<RemotePlanetVisitorUnBanEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetVisitorUnBanEvent event) {
        final UUID planetId = event.getPlanetId();
        final UUID visitorId = event.getUnbannedVisitorId();
        final UUID senderId = event.getPlayerId();

        final PlanetInstance planetInstance = planetManager.get(planetId);
        if (planetInstance == null) {
            ErrorLog.unexpectedError(
                    DebugSourceImpl.PLANET_EVENTS,
                    "Could not unban visitor %s from planet %s because the planet instance is null".formatted(
                            visitorId,
                            planetId
                    )
            );
            return;
        }

        PlanetVisitorUnBanCmdExecutor.handleVisitorUnBan(planetInstance, senderId, visitorId);
    }
}