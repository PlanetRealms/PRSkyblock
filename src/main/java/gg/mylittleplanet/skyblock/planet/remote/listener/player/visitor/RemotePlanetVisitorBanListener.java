package gg.mylittleplanet.skyblock.planet.remote.listener.player.visitor;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.cmd.sub.visitor.PlanetVisitorBanCmdExecutor;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.event.player.visitor.RemotePlanetVisitorBanEvent;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME need to add the actual logic to not allow the warp for banned visitors. And /tpa, /back etc..
@MLPRemoteListener(RemotePlanetVisitorBanEvent.class)
public class RemotePlanetVisitorBanListener implements PlanetEventSubscriber<RemotePlanetVisitorBanEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetVisitorBanEvent event) {
        final UUID planetId = event.getPlanetId();
        final UUID visitorId = event.getBannedVisitorId();
        final UUID senderId = event.getPlayerId();

        final PlanetInstance planetInstance = planetManager.get(planetId);
        if (planetInstance == null) {
            ErrorLog.unexpectedError(
                    DebugSourceImpl.PLANET_EVENTS,
                    "Could not ban visitor %s from planet %s because the planet instance is null".formatted(
                            visitorId,
                            planetId
                    )
            );
            return;
        }

        PlanetVisitorBanCmdExecutor.handleVisitorBan(planetInstance, senderId, visitorId);
    }
}